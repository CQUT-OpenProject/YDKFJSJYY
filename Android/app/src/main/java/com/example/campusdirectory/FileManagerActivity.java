package com.example.campusdirectory;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusdirectory.FileStorageHelper.StorageRoot;
import com.example.campusdirectory.FileStorageHelper.StorageStats;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class FileManagerActivity extends AppCompatActivity implements FileAdapter.Listener {
    private static final String STATE_ROOT = "storage_root";
    private static final String STATE_PATH = "current_path";

    private View rootView;
    private View addButton;
    private MaterialButton internalTab;
    private MaterialButton externalPrivateTab;
    private MaterialButton externalPublicTab;
    private TextView storageTitle;
    private TextView storageCapacity;
    private TextView currentPathView;
    private ImageButton parentButton;
    private View emptyContainer;
    private TextView emptyText;
    private MaterialButton requestPermissionButton;
    private FileAdapter adapter;

    private StorageRoot activeRoot = StorageRoot.INTERNAL;
    private File boundaryDir;
    private File currentDir;
    private int currentItemCount;

    private final ActivityResultLauncher<String> readPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (activeRoot == StorageRoot.EXTERNAL_PUBLIC) {
                    refreshDirectory();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_manager);

        rootView = findViewById(R.id.file_manager_root);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());
        toolbar.inflateMenu(R.menu.file_manager_toolbar);
        toolbar.setOnMenuItemClickListener(item -> handleToolbarAction(item.getItemId()));

        internalTab = findViewById(R.id.root_internal);
        externalPrivateTab = findViewById(R.id.root_external_private);
        externalPublicTab = findViewById(R.id.root_external_public);

        internalTab.setOnClickListener(view -> switchRoot(StorageRoot.INTERNAL));
        externalPrivateTab.setOnClickListener(view -> switchRoot(StorageRoot.EXTERNAL_PRIVATE));
        externalPublicTab.setOnClickListener(view -> switchRoot(StorageRoot.EXTERNAL_PUBLIC));

        storageTitle = findViewById(R.id.storage_title);
        storageCapacity = findViewById(R.id.storage_capacity);
        currentPathView = findViewById(R.id.current_path);
        parentButton = findViewById(R.id.parent_directory);
        parentButton.setOnClickListener(view -> navigateUp());

        emptyContainer = findViewById(R.id.file_empty_container);
        emptyText = findViewById(R.id.file_empty_text);
        requestPermissionButton = findViewById(R.id.request_storage_permission);
        requestPermissionButton.setOnClickListener(view ->
                readPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE));

        RecyclerView fileList = findViewById(R.id.file_list);
        fileList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FileAdapter(this);
        fileList.setAdapter(adapter);

        addButton = findViewById(R.id.add_file_entry);
        addButton.setOnClickListener(this::showCreateMenu);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!navigateUp()) {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        if (savedInstanceState != null) {
            String savedRoot = savedInstanceState.getString(STATE_ROOT);
            if (savedRoot != null) {
                activeRoot = StorageRoot.valueOf(savedRoot);
            }
            boundaryDir = FileStorageHelper.getBoundaryDirectory(this, activeRoot);
            String savedPath = savedInstanceState.getString(STATE_PATH);
            File candidate = savedPath == null ? null : new File(savedPath);
            if (candidate != null && candidate.isDirectory()
                    && FileStorageHelper.isWithinRoot(candidate, boundaryDir)) {
                currentDir = candidate;
            } else {
                currentDir = FileStorageHelper.getStartDirectory(this, activeRoot);
            }
            updateRootTabs();
            refreshDirectory();
        } else {
            switchRoot(StorageRoot.INTERNAL);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_ROOT, activeRoot.name());
        if (currentDir != null) {
            outState.putString(STATE_PATH, currentDir.getAbsolutePath());
        }
    }

    private void switchRoot(StorageRoot root) {
        activeRoot = root;
        boundaryDir = FileStorageHelper.getBoundaryDirectory(this, root);
        currentDir = FileStorageHelper.getStartDirectory(this, root);
        updateRootTabs();
        refreshDirectory();
    }

    private void updateRootTabs() {
        styleTab(internalTab, activeRoot == StorageRoot.INTERNAL);
        styleTab(externalPrivateTab, activeRoot == StorageRoot.EXTERNAL_PRIVATE);
        styleTab(externalPublicTab, activeRoot == StorageRoot.EXTERNAL_PUBLIC);
    }

    private void styleTab(MaterialButton button, boolean selected) {
        int primary = getColor(R.color.primary);
        int surface = getColor(R.color.surface);
        button.setTextColor(selected ? surface : primary);
        button.setBackgroundTintList(ColorStateList.valueOf(selected ? primary : surface));
        button.setStrokeColor(ColorStateList.valueOf(primary));
        button.setSelected(selected);
    }

    private void refreshDirectory() {
        storageTitle.setText(activeRoot.label);
        requestPermissionButton.setVisibility(View.GONE);
        currentItemCount = 0;

        if (currentDir == null || boundaryDir == null) {
            currentPathView.setText("-");
            storageCapacity.setText("");
            parentButton.setEnabled(false);
            parentButton.setAlpha(0.35f);
            adapter.submitList(Collections.emptyList());
            emptyContainer.setVisibility(View.VISIBLE);
            emptyText.setText(getString(R.string.external_unavailable, Environment.getExternalStorageState()));
            return;
        }

        currentPathView.setText(currentDir.getAbsolutePath());
        StorageStats stats = FileStorageHelper.queryStats(currentDir);
        if (stats != null) {
            storageCapacity.setText(getString(R.string.storage_capacity,
                    FileStorageHelper.formatSize(stats.availableBytes()),
                    FileStorageHelper.formatSize(stats.totalBytes())));
        } else {
            storageCapacity.setText("");
        }

        boolean canGoUp = !FileStorageHelper.isSameFile(currentDir, boundaryDir)
                && currentDir.getParentFile() != null
                && FileStorageHelper.isWithinRoot(currentDir.getParentFile(), boundaryDir);
        parentButton.setEnabled(canGoUp);
        parentButton.setAlpha(canGoUp ? 1.0f : 0.35f);

        if (activeRoot == StorageRoot.EXTERNAL_PUBLIC
                && Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2
                && ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            adapter.submitList(Collections.emptyList());
            emptyContainer.setVisibility(View.VISIBLE);
            emptyText.setText(R.string.public_storage_permission_needed);
            requestPermissionButton.setVisibility(View.VISIBLE);
            return;
        }

        List<FileItem> items = FileStorageHelper.listDirectory(currentDir);
        if (items == null) {
            adapter.submitList(Collections.emptyList());
            emptyContainer.setVisibility(View.VISIBLE);
            emptyText.setText(activeRoot == StorageRoot.EXTERNAL_PUBLIC
                    ? R.string.public_storage_restricted
                    : R.string.file_op_failed);
            return;
        }

        currentItemCount = items.size();
        adapter.submitList(items);
        if (items.isEmpty()) {
            emptyContainer.setVisibility(View.VISIBLE);
            emptyText.setText(R.string.empty_directory);
        } else {
            emptyContainer.setVisibility(View.GONE);
        }
    }

    private boolean navigateUp() {
        if (currentDir == null || boundaryDir == null
                || FileStorageHelper.isSameFile(currentDir, boundaryDir)) {
            return false;
        }
        File parent = currentDir.getParentFile();
        if (parent != null && FileStorageHelper.isWithinRoot(parent, boundaryDir)) {
            currentDir = parent;
            refreshDirectory();
            return true;
        }
        return false;
    }

    private boolean handleToolbarAction(int actionId) {
        if (actionId == R.id.action_new_file) {
            showCreateFileDialog();
        } else if (actionId == R.id.action_new_folder) {
            showCreateFolderDialog();
        } else if (actionId == R.id.action_refresh) {
            refreshDirectory();
        } else if (actionId == R.id.action_storage_info) {
            showStorageInfoDialog();
        } else {
            return false;
        }
        return true;
    }

    private void showCreateMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.getMenu().add(0, 1, 0, R.string.new_file);
        menu.getMenu().add(0, 2, 1, R.string.new_folder);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                showCreateFileDialog();
                return true;
            } else if (item.getItemId() == 2) {
                showCreateFolderDialog();
                return true;
            }
            return false;
        });
        menu.show();
    }

    private boolean ensureDirectoryWritable() {
        if (currentDir == null || FileStorageHelper.isReadOnlyDirectoryForCreate(this, currentDir)) {
            showMessage(getString(R.string.directory_read_only));
            return false;
        }
        return true;
    }

    private void showCreateFileDialog() {
        if (!ensureDirectoryWritable()) {
            return;
        }
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_text_editor, null);
        TextInputLayout nameLayout = view.findViewById(R.id.dialog_name_layout);
        TextInputEditText nameInput = view.findViewById(R.id.dialog_name_input);
        TextInputEditText contentInput = view.findViewById(R.id.dialog_content_input);
        nameLayout.setVisibility(View.VISIBLE);
        nameLayout.setPlaceholderText(getString(R.string.file_name_hint));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.new_file)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm, null)
                .show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            nameLayout.setError(null);
            String name = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
            if (!FileStorageHelper.isValidEntryName(name)) {
                nameLayout.setError(getString(R.string.invalid_entry_name));
                return;
            }
            File target = new File(currentDir, name);
            if (target.exists()) {
                nameLayout.setError(getString(R.string.entry_already_exists));
                return;
            }
            String content = contentInput.getText() == null ? "" : contentInput.getText().toString();
            try {
                FileStorageHelper.writeTextFile(target, content);
                dialog.dismiss();
                refreshDirectory();
                showMessage(getString(R.string.file_created, name));
            } catch (IOException ignored) {
                showMessage(getString(R.string.file_op_failed));
            }
        });
    }

    private void showCreateFolderDialog() {
        if (!ensureDirectoryWritable()) {
            return;
        }
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_text_editor, null);
        TextInputLayout nameLayout = view.findViewById(R.id.dialog_name_layout);
        TextInputEditText nameInput = view.findViewById(R.id.dialog_name_input);
        view.findViewById(R.id.dialog_content_layout).setVisibility(View.GONE);
        nameLayout.setVisibility(View.VISIBLE);
        nameLayout.setPlaceholderText(getString(R.string.folder_name_hint));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.new_folder)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm, null)
                .show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            nameLayout.setError(null);
            String name = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
            if (!FileStorageHelper.isValidEntryName(name)) {
                nameLayout.setError(getString(R.string.invalid_entry_name));
                return;
            }
            if (new File(currentDir, name).exists()) {
                nameLayout.setError(getString(R.string.entry_already_exists));
                return;
            }
            if (FileStorageHelper.createDirectory(currentDir, name)) {
                dialog.dismiss();
                refreshDirectory();
                showMessage(getString(R.string.folder_created, name));
            } else {
                showMessage(getString(R.string.file_op_failed));
            }
        });
    }

    private void showStorageInfoDialog() {
        String state = activeRoot == StorageRoot.INTERNAL || FileStorageHelper.isExternalMounted()
                ? getString(R.string.storage_state_mounted)
                : getString(R.string.storage_state_unavailable, Environment.getExternalStorageState());
        String path = currentDir == null ? "-" : currentDir.getAbsolutePath();
        StorageStats stats = FileStorageHelper.queryStats(currentDir);
        String total = stats == null ? "-" : FileStorageHelper.formatSize(stats.totalBytes());
        String available = stats == null ? "-" : FileStorageHelper.formatSize(stats.availableBytes());
        String used = stats == null ? "-" : FileStorageHelper.formatSize(stats.usedBytes());

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.storage_info)
                .setMessage(getString(R.string.storage_info_detail,
                        getString(activeRoot.label), state, path, total, available, used, currentItemCount))
                .setPositiveButton(R.string.close, null)
                .show();
    }

    @Override
    public void openItem(FileItem item) {
        if (item.directory()) {
            currentDir = item.file();
            refreshDirectory();
        } else if (FileStorageHelper.isTextEditable(item.file())) {
            showTextViewerDialog(item);
        } else {
            showMessage(getString(R.string.file_not_text_editable));
            showPropertiesDialog(item);
        }
    }

    @Override
    public void showActions(View anchor, FileItem item) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.inflate(R.menu.file_actions);
        menu.setOnMenuItemClickListener(menuItem -> handleItemAction(menuItem.getItemId(), item));
        menu.show();
    }

    private boolean handleItemAction(int actionId, FileItem item) {
        if (actionId == R.id.file_open) {
            openItem(item);
        } else if (actionId == R.id.file_rename) {
            showRenameDialog(item);
        } else if (actionId == R.id.file_properties) {
            showPropertiesDialog(item);
        } else if (actionId == R.id.file_delete) {
            showDeleteDialog(item);
        } else {
            return false;
        }
        return true;
    }

    private void showTextViewerDialog(FileItem item) {
        String content;
        try {
            content = FileStorageHelper.readTextFile(item.file());
        } catch (IOException ignored) {
            showMessage(getString(R.string.file_op_failed));
            return;
        }

        boolean readOnly = !item.writable() || FileStorageHelper.isProtectedSystemEntry(this, item.file());
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_text_editor, null);
        TextView hint = view.findViewById(R.id.dialog_file_hint);
        TextInputEditText contentInput = view.findViewById(R.id.dialog_content_input);
        contentInput.setText(content);

        if (readOnly) {
            hint.setVisibility(View.VISIBLE);
            hint.setText(R.string.file_read_only_hint);
            contentInput.setFocusable(false);
            contentInput.setCursorVisible(false);
            new MaterialAlertDialogBuilder(this)
                    .setTitle(item.name())
                    .setView(view)
                    .setPositiveButton(R.string.close, null)
                    .show();
        } else {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(item.name())
                    .setView(view)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.save, (dialog, which) -> {
                        String updated = contentInput.getText() == null ? "" : contentInput.getText().toString();
                        try {
                            FileStorageHelper.writeTextFile(item.file(), updated);
                            refreshDirectory();
                            showMessage(getString(R.string.file_saved, item.name()));
                        } catch (IOException ignored) {
                            showMessage(getString(R.string.file_op_failed));
                        }
                    })
                    .show();
        }
    }

    private void showRenameDialog(FileItem item) {
        if (FileStorageHelper.isProtectedSystemEntry(this, item.file())) {
            showMessage(getString(R.string.protected_delete_blocked));
            return;
        }
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_text_editor, null);
        TextInputLayout nameLayout = view.findViewById(R.id.dialog_name_layout);
        TextInputEditText nameInput = view.findViewById(R.id.dialog_name_input);
        view.findViewById(R.id.dialog_content_layout).setVisibility(View.GONE);
        nameLayout.setVisibility(View.VISIBLE);
        nameInput.setText(item.name());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.file_rename)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm, null)
                .show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            nameLayout.setError(null);
            String newName = nameInput.getText() == null ? "" : nameInput.getText().toString().trim();
            if (!FileStorageHelper.isValidEntryName(newName)) {
                nameLayout.setError(getString(R.string.invalid_entry_name));
                return;
            }
            if (newName.equals(item.name())) {
                dialog.dismiss();
                return;
            }
            File parent = item.file().getParentFile();
            if (parent != null && new File(parent, newName).exists()) {
                nameLayout.setError(getString(R.string.entry_already_exists));
                return;
            }
            if (FileStorageHelper.rename(item.file(), newName)) {
                dialog.dismiss();
                refreshDirectory();
                showMessage(getString(R.string.file_renamed, newName));
            } else {
                showMessage(getString(R.string.file_op_failed));
            }
        });
    }

    private void showPropertiesDialog(FileItem item) {
        String type = getString(item.directory() ? R.string.file_type_dir : R.string.file_type_regular);
        String size = item.directory()
                ? (item.childCount() >= 0 ? getString(R.string.folder_item_count, item.childCount()) : "-")
                : FileStorageHelper.formatSize(item.sizeBytes());
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.file_properties)
                .setMessage(getString(R.string.file_properties_detail,
                        item.name(),
                        type,
                        item.file().getAbsolutePath(),
                        size,
                        FileStorageHelper.formatTime(item.lastModified()),
                        getString(item.readable() ? R.string.yes : R.string.no),
                        getString(item.writable() ? R.string.yes : R.string.no)))
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showDeleteDialog(FileItem item) {
        if (FileStorageHelper.isProtectedSystemEntry(this, item.file())) {
            showMessage(getString(R.string.protected_delete_blocked));
            return;
        }
        String message = item.directory()
                ? getString(R.string.confirm_delete_folder, item.name())
                : getString(R.string.confirm_delete, item.name());
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.file_delete)
                .setMessage(message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (FileStorageHelper.deleteRecursively(item.file())) {
                        refreshDirectory();
                        showMessage(getString(R.string.file_deleted, item.name()));
                    } else {
                        showMessage(getString(R.string.file_op_failed));
                    }
                })
                .show();
    }

    private void showMessage(CharSequence text) {
        Snackbar.make(rootView, text, Snackbar.LENGTH_SHORT)
                .setAnchorView(addButton)
                .show();
    }
}
