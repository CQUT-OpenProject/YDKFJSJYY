package com.example.campusdirectory;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class UserManageActivity extends AppCompatActivity implements UserAdapter.Listener {
    private static final String STATE_ROLE_FILTER = "role_filter";

    private UserStore store;
    private UserAdapter adapter;
    private View root;
    private View addButton;
    private View empty;
    private TextInputEditText searchInput;

    private MaterialButton filterAll;
    private MaterialButton filterStudent;
    private MaterialButton filterTeacher;
    private MaterialButton filterAdmin;

    private String roleFilter = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_manage);

        root = findViewById(R.id.user_manage_root);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());
        toolbar.inflateMenu(R.menu.user_manage_toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_db_info) {
                showDbInfo();
                return true;
            } else if (item.getItemId() == R.id.action_refresh_users) {
                reloadUsers();
                return true;
            }
            return false;
        });

        filterAll = findViewById(R.id.filter_all);
        filterStudent = findViewById(R.id.filter_student);
        filterTeacher = findViewById(R.id.filter_teacher);
        filterAdmin = findViewById(R.id.filter_admin);

        filterAll.setOnClickListener(view -> setRoleFilter(""));
        filterStudent.setOnClickListener(view -> setRoleFilter("学生"));
        filterTeacher.setOnClickListener(view -> setRoleFilter("教师"));
        filterAdmin.setOnClickListener(view -> setRoleFilter("管理员"));

        searchInput = findViewById(R.id.search_users);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                reloadUsers();
            }
        });

        addButton = findViewById(R.id.add_user);
        addButton.setOnClickListener(view -> startActivity(UserEditActivity.create(this)));

        store = new UserStore(this);
        empty = findViewById(R.id.empty_users);
        RecyclerView list = findViewById(R.id.user_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(this);
        list.setAdapter(adapter);

        if (savedInstanceState != null) {
            roleFilter = savedInstanceState.getString(STATE_ROLE_FILTER, "");
        }
        updateFilterButtons();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_ROLE_FILTER, roleFilter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadUsers();
    }

    private void setRoleFilter(String filter) {
        roleFilter = filter;
        updateFilterButtons();
        reloadUsers();
    }

    private void updateFilterButtons() {
        styleFilter(filterAll, roleFilter.isEmpty());
        styleFilter(filterStudent, "学生".equals(roleFilter));
        styleFilter(filterTeacher, "教师".equals(roleFilter));
        styleFilter(filterAdmin, "管理员".equals(roleFilter));
    }

    private void styleFilter(MaterialButton button, boolean selected) {
        int primary = getColor(R.color.primary);
        int surface = getColor(R.color.surface);
        button.setTextColor(selected ? surface : primary);
        button.setBackgroundTintList(ColorStateList.valueOf(selected ? primary : surface));
        button.setStrokeColor(ColorStateList.valueOf(primary));
        button.setSelected(selected);
    }

    private void reloadUsers() {
        String keyword = searchInput.getText() == null ? "" : searchInput.getText().toString();
        List<UserAccount> users = store.query(keyword, roleFilter);
        adapter.submitList(users);
        empty.setVisibility(users.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDbInfo() {
        String path = getDatabasePath(UserStore.DB_NAME).getAbsolutePath();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.db_info)
                .setMessage(getString(R.string.db_info_detail,
                        UserStore.DB_NAME,
                        UserStore.DB_VERSION,
                        UserStore.TABLE,
                        store.count(),
                        path))
                .setPositiveButton(R.string.close, null)
                .show();
    }

    @Override
    public void editUser(UserAccount user) {
        startActivity(UserEditActivity.edit(this, user.id()));
    }

    @Override
    public void showActions(View anchor, UserAccount user) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.inflate(R.menu.user_actions);
        menu.setOnMenuItemClickListener(item -> handleAction(item.getItemId(), user));
        menu.show();
    }

    private boolean handleAction(int actionId, UserAccount user) {
        if (actionId == R.id.user_detail) {
            String emptyText = getString(R.string.user_detail_empty);
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.user_detail)
                    .setMessage(getString(R.string.user_detail_text,
                            user.id(),
                            user.username(),
                            user.role(),
                            user.phone().isEmpty() ? emptyText : user.phone(),
                            user.email().isEmpty() ? emptyText : user.email(),
                            FileStorageHelper.formatTime(user.createdAt())))
                    .setPositiveButton(R.string.close, null)
                    .show();
        } else if (actionId == R.id.user_edit) {
            editUser(user);
        } else if (actionId == R.id.user_delete) {
            if (store.count() <= 1) {
                showMessage(getString(R.string.user_delete_last_blocked));
                return true;
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.delete_user)
                    .setMessage(getString(R.string.confirm_delete, user.username()))
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        if (store.delete(user.id())) {
                            reloadUsers();
                            showMessage(getString(R.string.user_deleted, user.username()));
                        }
                    })
                    .show();
        } else {
            return false;
        }
        return true;
    }

    private void showMessage(CharSequence text) {
        Snackbar.make(root, text, Snackbar.LENGTH_SHORT)
                .setAnchorView(addButton)
                .show();
    }

    @Override
    protected void onDestroy() {
        store.close();
        super.onDestroy();
    }
}
