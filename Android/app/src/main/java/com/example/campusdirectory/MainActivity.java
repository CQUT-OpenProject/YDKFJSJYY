package com.example.campusdirectory;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "ActivityLifecycle";
    private TextInputEditText username;
    private TextInputEditText password;
    private TextView message;
    private MaterialAutoCompleteTextView role;
    private String[] roles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "MainActivity.onCreate");
        setContentView(R.layout.activity_main);

        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        message = findViewById(R.id.login_message);
        role = findViewById(R.id.role);
        roles = getResources().getStringArray(R.array.roles);
        role.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, roles));
        if (savedInstanceState == null && roles.length > 0) {
            role.setText(roles[0], false);
        }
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
        super.onDestroy();
        Log.d(TAG, "MainActivity.onDestroy");
    }

    private void logIn() {
        String name = username.getText() == null ? "" : username.getText().toString().trim();
        CharSequence pass = password.getText() == null ? "" : password.getText();
        if ("demo".equals(name) && "123456".contentEquals(pass)) {
            message.setText(null);
            Intent home = new Intent(this, UserActivity.class);
            home.putExtra(UserActivity.EXTRA_USERNAME, name);
            String selectedRole = role.getText() == null ? "" : role.getText().toString();
            home.putExtra(UserActivity.EXTRA_ROLE, selectedRole.isEmpty() && roles.length > 0 ? roles[0] : selectedRole);
            startActivity(home);
        } else {
            message.setText(R.string.login_error);
        }
    }

    private void clearForm() {
        username.setText(null);
        password.setText(null);
        message.setText(null);
        if (roles.length > 0) {
            role.setText(roles[0], false);
        }
    }
}
