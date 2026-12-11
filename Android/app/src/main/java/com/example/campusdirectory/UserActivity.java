package com.example.campusdirectory;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class UserActivity extends AppCompatActivity {
    private static final String TAG = "ActivityLifecycle";
    static final String EXTRA_USERNAME = "username";
    static final String EXTRA_ROLE = "role";
    private static final String STATE_CATEGORY = "selected_category";

    private RecyclerView grid;
    private DirectoryCategory selected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "UserActivity.onCreate");
        setContentView(R.layout.activity_user);

        TextView welcome = findViewById(R.id.welcome);
        welcome.setText(getString(R.string.welcome, getIntent().getStringExtra(EXTRA_USERNAME)));
        TextView role = findViewById(R.id.signed_in_role);
        role.setText(getString(R.string.signed_in_role, getIntent().getStringExtra(EXTRA_ROLE)));

        grid = findViewById(R.id.directory_grid);
        grid.setLayoutManager(new GridLayoutManager(this, 4));

        DirectoryCategory initial = savedInstanceState == null ? DirectoryCategory.ALL
                : DirectoryCategory.valueOf(savedInstanceState.getString(STATE_CATEGORY, DirectoryCategory.ALL.name()));

        TabLayout categories = findViewById(R.id.categories);
        for (DirectoryCategory category : DirectoryCategory.values()) {
            TabLayout.Tab tab = categories.newTab().setText(category.label).setTag(category);
            categories.addTab(tab, category == initial);
        }
        categories.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getTag() instanceof DirectoryCategory category) {
                    selectCategory(category);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        selectCategory(initial);
    }

    private void selectCategory(DirectoryCategory category) {
        selected = category;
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
        grid.setAdapter(new MenuAdapter(shortcuts));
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
