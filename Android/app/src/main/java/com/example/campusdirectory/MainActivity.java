package com.example.campusdirectory;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "ActivityLifecycle";
    static final String EXTRA_LOGOUT = "logout";

    private LoginPrefs prefs;
    private UserStore userStore;
    private TextInputEditText username;
    private TextInputEditText password;
    private TextView message;
    private MaterialAutoCompleteTextView role;
    private MaterialCheckBox rememberPassword;
    private MaterialCheckBox autoLogin;
    private String[] roles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "MainActivity.onCreate");
        prefs = new LoginPrefs(this);
        userStore = new UserStore(this);
        roles = getResources().getStringArray(R.array.roles);

        boolean fromLogout = getIntent().getBooleanExtra(EXTRA_LOGOUT, false);
        if (savedInstanceState == null && !fromLogout && prefs.isAutoLogin()) {
            String savedUser = prefs.getUsername();
            String savedPass = prefs.getPassword();
            UserAccount matched = userStore.authenticate(savedUser, savedPass);
            if (matched != null) {
                Toast.makeText(this, R.string.auto_login_notice, Toast.LENGTH_SHORT).show();
                openHome(matched.username(), resolveRole(matched.role()));
                finish();
                return;
            }
        }

        setContentView(R.layout.activity_main);

        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        message = findViewById(R.id.login_message);
        role = findViewById(R.id.role);
        rememberPassword = findViewById(R.id.remember_password);
        autoLogin = findViewById(R.id.auto_login);

        role.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, roles));
        if (savedInstanceState == null) {
            restoreSavedLogin();
        }

        autoLogin.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && !rememberPassword.isChecked()) {
                rememberPassword.setChecked(true);
            }
        });
        rememberPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked && autoLogin.isChecked()) {
                autoLogin.setChecked(false);
            }
        });

        findViewById(R.id.login).setOnClickListener(view -> logIn());
        findViewById(R.id.reset).setOnClickListener(view -> clearForm());
        findViewById(R.id.cancel).setOnClickListener(view -> clearForm());
        password.setOnEditorActionListener((view, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) {
                logIn();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "MainActivity.onStart");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "MainActivity.onRestart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "MainActivity.onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "MainActivity.onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "MainActivity.onStop");
    }

    @Override
    protected void onDestroy() {
        if (userStore != null) {
            userStore.close();
        }
        super.onDestroy();
        Log.d(TAG, "MainActivity.onDestroy");
    }

    private void restoreSavedLogin() {
        boolean remember = prefs.isRememberPassword();
        rememberPassword.setChecked(remember);
        autoLogin.setChecked(remember && prefs.isAutoLogin());
        if (remember) {
            username.setText(prefs.getUsername());
            password.setText(prefs.getPassword());
            role.setText(resolveRole(prefs.getRole()), false);
        } else if (roles.length > 0) {
            role.setText(roles[0], false);
        }
    }

    private void logIn() {
        String name = username.getText() == null ? "" : username.getText().toString().trim();
        String pass = password.getText() == null ? "" : password.getText().toString();
        UserAccount matched = userStore.authenticate(name, pass);
        if (matched != null) {
            message.setText(null);
            String selectedRole = resolveRole(matched.role());
            if (rememberPassword.isChecked()) {
                prefs.saveCredentials(matched.username(), pass, selectedRole, autoLogin.isChecked());
            } else {
                prefs.clearCredentials();
            }
            openHome(matched.username(), selectedRole);
        } else {
            message.setText(R.string.login_error);
        }
    }

    private void openHome(String name, String selectedRole) {
        Intent home = new Intent(this, UserActivity.class);
        home.putExtra(UserActivity.EXTRA_USERNAME, name);
        home.putExtra(UserActivity.EXTRA_ROLE, selectedRole);
        startActivity(home);
    }

    private String resolveRole(String candidate) {
        if (candidate != null && !candidate.isEmpty()) {
            return candidate;
        }
        return roles.length > 0 ? roles[0] : "";
    }

    private void clearForm() {
        username.setText(null);
        password.setText(null);
        message.setText(null);
        rememberPassword.setChecked(false);
        autoLogin.setChecked(false);
        prefs.clearCredentials();
        if (roles.length > 0) {
            role.setText(roles[0], false);
        }
    }
}
