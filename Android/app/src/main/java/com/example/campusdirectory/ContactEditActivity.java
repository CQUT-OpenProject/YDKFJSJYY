package com.example.campusdirectory;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class ContactEditActivity extends AppCompatActivity {
    private static final String EXTRA_ID = "contact_id";
    private static final String EXTRA_DEFAULT_GROUP = "default_group";
    private static final String STATE_GROUP_INDEX = "selected_group_index";
    private static final long NEW_CONTACT = -1;

    private ContactStore store;
    private long id;
    private TextInputLayout nameLayout;
    private TextInputLayout phoneLayout;
    private TextInputLayout homepageLayout;
    private TextInputEditText name;
    private TextInputEditText phone;
    private TextInputEditText homepage;
    private MaterialAutoCompleteTextView group;
    private List<String> groupLabels;
    private int selectedGroupIndex;

    static Intent create(Context context, ContactGroup defaultGroup) {
        Intent intent = new Intent(context, ContactEditActivity.class);
        if (defaultGroup != null) {
            intent.putExtra(EXTRA_DEFAULT_GROUP, defaultGroup.name());
        }
        return intent;
    }

    static Intent edit(Context context, long id) {
        return new Intent(context, ContactEditActivity.class).putExtra(EXTRA_ID, id);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_edit);
        store = new ContactStore(this);
        id = getIntent().getLongExtra(EXTRA_ID, NEW_CONTACT);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(id == NEW_CONTACT ? R.string.new_contact : R.string.edit_contact);
        toolbar.setNavigationOnClickListener(view -> finish());

        nameLayout = findViewById(R.id.edit_name_layout);
        phoneLayout = findViewById(R.id.edit_phone_layout);
        homepageLayout = findViewById(R.id.edit_homepage_layout);
        name = findViewById(R.id.edit_name);
        phone = findViewById(R.id.edit_phone);
        homepage = findViewById(R.id.edit_homepage);
        group = findViewById(R.id.edit_group);

        groupLabels = new ArrayList<>();
        for (ContactGroup value : ContactGroup.values()) {
            groupLabels.add(getString(value.label));
        }
        group.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, groupLabels));
        group.setOnItemClickListener((parent, view, position, rowId) -> selectedGroupIndex = position);

        findViewById(R.id.save).setOnClickListener(view -> save());
        if (savedInstanceState == null) {
            loadForm();
        } else {
            selectedGroupIndex = savedInstanceState.getInt(STATE_GROUP_INDEX, 0);
            group.setText(groupLabels.get(selectedGroupIndex), false);
        }
    }

    private void loadForm() {
        if (id == NEW_CONTACT) {
            String defaultGroup = getIntent().getStringExtra(EXTRA_DEFAULT_GROUP);
            selectedGroupIndex = defaultGroup != null ? ContactGroup.valueOf(defaultGroup).ordinal() : 0;
            group.setText(groupLabels.get(selectedGroupIndex), false);
            return;
        }
        Contact contact = store.find(id);
        if (contact == null) {
            Toast.makeText(this, R.string.contact_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        name.setText(contact.name());
        phone.setText(contact.phone());
        selectedGroupIndex = contact.group().ordinal();
        group.setText(groupLabels.get(selectedGroupIndex), false);
        homepage.setText(contact.homepage());
    }

    private void save() {
        if (isFinishing()) {
            return;
        }
        nameLayout.setError(null);
        phoneLayout.setError(null);
        homepageLayout.setError(null);

        String displayName = name.getText() == null ? "" : name.getText().toString().trim();
        String number = phone.getText() == null ? "" : phone.getText().toString().trim();
        String address = homepage.getText() == null ? "" : homepage.getText().toString().trim();
        if (displayName.isEmpty()) {
            nameLayout.setError(getString(R.string.name_required));
            name.requestFocus();
            return;
        }
        if (!Patterns.PHONE.matcher(number).matches()) {
            phoneLayout.setError(getString(R.string.invalid_phone));
            phone.requestFocus();
            return;
        }
        if (!address.isEmpty()) {
            Uri uri = Uri.parse(address).normalizeScheme();
            if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))
                    || TextUtils.isEmpty(uri.getHost())) {
                homepageLayout.setError(getString(R.string.invalid_homepage));
                homepage.requestFocus();
                return;
            }
            address = uri.toString();
        }

        ContactGroup selected = ContactGroup.values()[selectedGroupIndex];
        if (id == NEW_CONTACT) {
            store.add(displayName, number, selected, address);
        } else if (!store.update(id, displayName, number, selected, address)) {
            Toast.makeText(this, R.string.contact_missing, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt(STATE_GROUP_INDEX, selectedGroupIndex);
    }

    @Override
    protected void onDestroy() {
        store.close();
        super.onDestroy();
    }
}
