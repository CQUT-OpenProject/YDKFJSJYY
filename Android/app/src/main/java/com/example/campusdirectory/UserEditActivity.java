package com.example.campusdirectory;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class UserEditActivity extends AppCompatActivity {
    private static final String EXTRA_ID = "user_id";
    private static final long NEW_USER = -1;

    private UserStore store;
    private long id;
    private String[] roles;

    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout phoneLayout;
    private TextInputLayout emailLayout;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private MaterialAutoCompleteTextView roleInput;
    private TextInputEditText phoneInput;
    private TextInputEditText emailInput;
    private TextView dbInfo;

    static Intent create(Context context) {
        return new Intent(context, UserEditActivity.class);
    }

    static Intent edit(Context context, long id) {
        return new Intent(context, UserEditActivity.class).putExtra(EXTRA_ID, id);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_edit);

        store = new UserStore(this);
        id = getIntent().getLongExtra(EXTRA_ID, NEW_USER);
        roles = getResources().getStringArray(R.array.roles);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(id == NEW_USER ? R.string.new_user : R.string.edit_user);
        toolbar.setNavigationOnClickListener(view -> finish());

        usernameLayout = findViewById(R.id.edit_username_layout);
        passwordLayout = findViewById(R.id.edit_password_layout);
        phoneLayout = findViewById(R.id.edit_user_phone_layout);
        emailLayout = findViewById(R.id.edit_email_layout);

        usernameInput = findViewById(R.id.edit_username);
        passwordInput = findViewById(R.id.edit_password);
        roleInput = findViewById(R.id.edit_role);
        phoneInput = findViewById(R.id.edit_user_phone);
        emailInput = findViewById(R.id.edit_email);
        dbInfo = findViewById(R.id.user_db_info);

        roleInput.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, roles));
        findViewById(R.id.save_user).setOnClickListener(view -> save());

        if (savedInstanceState == null) {
            loadForm();
        } else {
            updateDbInfo();
        }
    }

    private void loadForm() {
        updateDbInfo();
        if (id == NEW_USER) {
            if (roles.length > 0) {
                roleInput.setText(roles[0], false);
            }
            return;
        }
        UserAccount user = store.findById(id);
        if (user == null) {
            Toast.makeText(this, R.string.user_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        usernameInput.setText(user.username());
        passwordInput.setText(user.password());
        roleInput.setText(user.role(), false);
        phoneInput.setText(user.phone());
        emailInput.setText(user.email());
    }

    private void updateDbInfo() {
        if (id == NEW_USER) {
            dbInfo.setText(R.string.user_db_new);
        } else {
            dbInfo.setText(getString(R.string.user_db_existing, id));
        }
    }

    private void save() {
        usernameLayout.setError(null);
        passwordLayout.setError(null);
        phoneLayout.setError(null);
        emailLayout.setError(null);

        String username = usernameInput.getText() == null ? "" : usernameInput.getText().toString().trim();
        String password = passwordInput.getText() == null ? "" : passwordInput.getText().toString();
        String role = roleInput.getText() == null ? "" : roleInput.getText().toString().trim();
        String phone = phoneInput.getText() == null ? "" : phoneInput.getText().toString().trim();
        String email = emailInput.getText() == null ? "" : emailInput.getText().toString().trim();

        if (username.isEmpty()) {
            usernameLayout.setError(getString(R.string.user_username_required));
            usernameInput.requestFocus();
            return;
        }
        if (store.existsByUsername(username, id)) {
            usernameLayout.setError(getString(R.string.user_username_exists));
            usernameInput.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.user_password_required));
            passwordInput.requestFocus();
            return;
        }
        if (password.length() < 4) {
            passwordLayout.setError(getString(R.string.user_password_too_short));
            passwordInput.requestFocus();
            return;
        }
        if (!phone.isEmpty() && !Patterns.PHONE.matcher(phone).matches()) {
            phoneLayout.setError(getString(R.string.invalid_phone));
            phoneInput.requestFocus();
            return;
        }
        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.user_invalid_email));
            emailInput.requestFocus();
            return;
        }
        if (role.isEmpty() && roles.length > 0) {
            role = roles[0];
        }

        boolean ok;
        if (id == NEW_USER) {
            ok = store.insert(username, password, role, phone, email) != -1;
        } else {
            ok = store.update(id, username, password, role, phone, email);
        }

        if (!ok) {
            Toast.makeText(this, R.string.user_save_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, R.string.user_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        store.close();
        super.onDestroy();
    }
}
