package com.example.campusdirectory;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UserActivity extends AppCompatActivity {
    private static final String TAG = "ActivityLifecycle";
    static final String EXTRA_USERNAME = "username";
    static final String EXTRA_ROLE = "role";
    private static final String STATE_CATEGORY = "selected_category";

    private RecyclerView grid;
    private CategoryAdapter categoryAdapter;
    private DirectoryCategory selected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "UserActivity.onCreate");
        setContentView(R.layout.activity_user);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.user_toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                logout();
                return true;
            }
            return false;
        });

        TextView welcome = findViewById(R.id.welcome);
        welcome.setText(getString(R.string.welcome, getIntent().getStringExtra(EXTRA_USERNAME)));
        TextView role = findViewById(R.id.signed_in_role);
        role.setText(getString(R.string.signed_in_role, getIntent().getStringExtra(EXTRA_ROLE)));

        grid = findViewById(R.id.directory_grid);
        grid.setLayoutManager(new GridLayoutManager(this, 4));

        DirectoryCategory initial = savedInstanceState == null ? DirectoryCategory.ALL
                : DirectoryCategory.valueOf(savedInstanceState.getString(STATE_CATEGORY, DirectoryCategory.ALL.name()));

        RecyclerView categories = findViewById(R.id.categories);
        categories.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(
                this, RecyclerView.HORIZONTAL, false));
        categoryAdapter = new CategoryAdapter(this::selectCategory);
        categoryAdapter.submitCategories(Arrays.asList(DirectoryCategory.values()), initial);
        categories.setAdapter(categoryAdapter);
        selectCategory(initial);
    }

    private void selectCategory(DirectoryCategory category) {
        selected = category;
        if (categoryAdapter != null) {
            categoryAdapter.setSelected(category);
        }
        List<MenuAdapter.Entry> shortcuts = new ArrayList<>();
        if (category == DirectoryCategory.ALL) {
            shortcuts.add(new MenuAdapter.Entry(R.string.all_contacts, R.drawable.ic_directory,
                    () -> startActivity(ContactsActivity.forGroup(this, null))));
        }
        for (ContactGroup group : ContactGroup.values()) {
            if (category == DirectoryCategory.ALL || group.category == category) {
                shortcuts.add(new MenuAdapter.Entry(group.label, group.icon,
                        () -> startActivity(ContactsActivity.forGroup(this, group))));
            }
        }
        if (category == DirectoryCategory.ALL || category == DirectoryCategory.TOOLS) {
            shortcuts.add(new MenuAdapter.Entry(R.string.memos, R.drawable.ic_memo,
                    () -> startActivity(new Intent(this, MemoActivity.class))));
            shortcuts.add(new MenuAdapter.Entry(R.string.file_manager, R.drawable.ic_files,
                    () -> startActivity(new Intent(this, FileManagerActivity.class))));
            shortcuts.add(new MenuAdapter.Entry(R.string.user_management, R.drawable.ic_user_manage,
                    () -> startActivity(new Intent(this, UserManageActivity.class))));
        }
        grid.setAdapter(new MenuAdapter(shortcuts));
    }

    private void logout() {
        new LoginPrefs(this).disableAutoLogin();
        Intent login = new Intent(this, MainActivity.class);
        login.putExtra(MainActivity.EXTRA_LOGOUT, true);
        login.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(login);
        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString(STATE_CATEGORY, selected.name());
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
