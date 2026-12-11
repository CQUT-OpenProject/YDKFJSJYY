package com.example.campusdirectory;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {
    private static final String TAG = "ActivityLifecycle";
    static final String EXTRA_USERNAME = "username";
    static final String EXTRA_ROLE = "role";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "UserActivity.onCreate");
        setContentView(R.layout.activity_user);

        TextView welcome = findViewById(R.id.welcome);
        welcome.setText(getString(R.string.welcome, getIntent().getStringExtra(EXTRA_USERNAME)));
        TextView role = findViewById(R.id.signed_in_role);
        role.setText(getString(R.string.signed_in_role, getIntent().getStringExtra(EXTRA_ROLE)));
        findViewById(R.id.open_contacts).setOnClickListener(view ->
                startActivity(new Intent(this, ContactsActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "UserActivity.onStart");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "UserActivity.onRestart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "UserActivity.onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "UserActivity.onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "UserActivity.onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "UserActivity.onDestroy");
    }
}
