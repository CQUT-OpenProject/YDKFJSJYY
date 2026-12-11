package com.example.campusdirectory;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    private TextInputEditText username;
    private TextInputEditText password;
    private TextView message;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        message = findViewById(R.id.login_message);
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

    private void logIn() {
        String name = username.getText() == null ? "" : username.getText().toString().trim();
        CharSequence pass = password.getText() == null ? "" : password.getText();
        if ("demo".equals(name) && "123456".contentEquals(pass)) {
            message.setText(null);
            Intent home = new Intent(this, UserActivity.class);
            home.putExtra(UserActivity.EXTRA_USERNAME, name);
            startActivity(home);
        } else {
            message.setText(R.string.login_error);
        }
    }

    private void clearForm() {
        username.setText(null);
        password.setText(null);
        message.setText(null);
    }
}
