package com.example.campusdirectory;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class ContactsActivity extends AppCompatActivity implements ContactAdapter.Listener {
    private static final String EXTRA_GROUP = "group";
    private ContactGroup group;
    private ContactStore store;
    private ContactAdapter adapter;
    private View root;
    private View empty;

    static Intent forGroup(Context context, ContactGroup group) {
        Intent intent = new Intent(context, ContactsActivity.class);
        if (group != null) {
            intent.putExtra(EXTRA_GROUP, group.name());
        }
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);

        root = findViewById(R.id.contacts_root);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());
        String groupCode = getIntent().getStringExtra(EXTRA_GROUP);
        if (groupCode != null) {
            group = ContactGroup.valueOf(groupCode);
            toolbar.setTitle(group.label);
        }

        store = new ContactStore(this);
        empty = findViewById(R.id.empty_contacts);
        RecyclerView list = findViewById(R.id.contact_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(this);
        list.setAdapter(adapter);
        reloadContacts();
    }

    private void reloadContacts() {
        List<Contact> contacts = store.list(group);
        adapter.submitList(contacts);
        empty.setVisibility(contacts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void showContact(Contact contact) {
        Snackbar.make(root, getString(R.string.contact_summary, contact.name(),
                getString(contact.group().label), contact.phone()), Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void showActions(View anchor, Contact contact) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.inflate(R.menu.contact_actions);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.copy_phone) {
                ClipboardManager clipboard = getSystemService(ClipboardManager.class);
                clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.phone), contact.phone()));
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    Snackbar.make(root, R.string.phone_copied, Snackbar.LENGTH_SHORT).show();
                }
                return true;
            }
            return false;
        });
        menu.show();
    }

    @Override
    protected void onDestroy() {
        store.close();
        super.onDestroy();
    }
}
