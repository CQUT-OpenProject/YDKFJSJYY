package com.example.campusdirectory;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {
    static final String EXTRA_USERNAME = "username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        TextView welcome = findViewById(R.id.welcome);
        welcome.setText(getString(R.string.welcome, getIntent().getStringExtra(EXTRA_USERNAME)));
    }
}
