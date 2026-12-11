package com.example.campusdirectory;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class ContactsActivity extends AppCompatActivity implements ContactAdapter.Listener {
    private static final String EXTRA_GROUP = "group";
    private ContactGroup group;
    private ContactStore store;
    private ContactAdapter adapter;
    private View root;
    private View addButton;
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
        addButton = findViewById(R.id.add_contact);
        addButton.setOnClickListener(view ->
                startActivity(ContactEditActivity.create(this, group)));

        store = new ContactStore(this);
        empty = findViewById(R.id.empty_contacts);
        RecyclerView list = findViewById(R.id.contact_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(this);
        list.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadContacts();
    }

    private void reloadContacts() {
        List<Contact> contacts = store.list(group);
        adapter.submitList(contacts);
        empty.setVisibility(contacts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showMessage(CharSequence text) {
        Snackbar.make(root, text, Snackbar.LENGTH_SHORT)
                .setAnchorView(addButton)
                .show();
    }

    @Override
    public void showContact(Contact contact) {
        showMessage(getString(R.string.contact_summary, contact.name(),
                getString(contact.group().label), contact.phone()));
    }

    @Override
    public void showActions(View anchor, Contact contact) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.inflate(R.menu.contact_actions);
        menu.getMenu().findItem(R.id.open_homepage).setVisible(!contact.homepage().isEmpty());
        menu.setOnMenuItemClickListener(item -> handleAction(item.getItemId(), contact));
        menu.show();
    }

    private boolean handleAction(int action, Contact contact) {
        if (action == R.id.copy_phone) {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.phone), contact.phone()));
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                showMessage(getString(R.string.phone_copied));
            }
        } else if (action == R.id.dial) {
            openExternal(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", contact.phone(), null)));
        } else if (action == R.id.sms) {
            openExternal(new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", contact.phone(), null)));
        } else if (action == R.id.open_homepage) {
            openExternal(new Intent(Intent.ACTION_VIEW, Uri.parse(contact.homepage())));
        } else if (action == R.id.share) {
            String details = getString(R.string.share_details, contact.name(),
                    getString(contact.group().label), contact.phone());
            if (!contact.homepage().isEmpty()) {
                details += "\n" + contact.homepage();
            }
            Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, details);
            openExternal(Intent.createChooser(send, getString(R.string.share_contact)));
        } else if (action == R.id.edit) {
            startActivity(ContactEditActivity.edit(this, contact.id()));
        } else if (action == R.id.delete) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.delete_contact)
                    .setMessage(getString(R.string.confirm_delete, contact.name()))
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        store.delete(contact.id());
                        reloadContacts();
                    }).show();
        } else {
            return false;
        }
        return true;
    }

    private void openExternal(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            showMessage(getString(R.string.no_handler));
        }
    }

    @Override
    protected void onDestroy() {
        store.close();
        super.onDestroy();
    }
}
