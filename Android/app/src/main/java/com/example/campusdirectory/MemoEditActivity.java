package com.example.campusdirectory;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MemoEditActivity extends AppCompatActivity {
    private static final String EXTRA_FILE_NAME = "file_name";

    private MemoStore store;
    private String existingFileName;
    private TextInputLayout titleLayout;
    private TextInputEditText titleInput;
    private TextInputEditText contentInput;
    private TextView storageInfo;

    static Intent create(Context context) {
        return new Intent(context, MemoEditActivity.class);
    }

    static Intent edit(Context context, String fileName) {
        return new Intent(context, MemoEditActivity.class).putExtra(EXTRA_FILE_NAME, fileName);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memo_edit);

        store = new MemoStore(this);
        existingFileName = getIntent().getStringExtra(EXTRA_FILE_NAME);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(existingFileName == null ? R.string.new_memo : R.string.edit_memo);
        toolbar.setNavigationOnClickListener(view -> finish());

        titleLayout = findViewById(R.id.edit_memo_title_layout);
        titleInput = findViewById(R.id.edit_memo_title);
        contentInput = findViewById(R.id.edit_memo_content);
        storageInfo = findViewById(R.id.memo_storage_info);

        findViewById(R.id.save_memo).setOnClickListener(view -> save());

        if (savedInstanceState == null) {
            loadMemo();
        } else {
            updateStorageInfo(null);
        }
    }

    private void loadMemo() {
        if (existingFileName == null) {
            updateStorageInfo(null);
            return;
        }
        Memo memo = store.read(existingFileName);
        if (memo == null) {
            Toast.makeText(this, R.string.memo_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        titleInput.setText(memo.title());
        contentInput.setText(memo.content());
        updateStorageInfo(memo);
    }

    private void updateStorageInfo(Memo memo) {
        if (memo != null) {
            storageInfo.setText(getString(R.string.memo_storage_existing,
                    memo.fileName(), FileStorageHelper.formatSize(memo.sizeBytes())));
        } else if (existingFileName != null) {
            Memo latest = store.read(existingFileName);
            storageInfo.setText(latest == null
                    ? getString(R.string.memo_storage_new)
                    : getString(R.string.memo_storage_existing,
                    latest.fileName(), FileStorageHelper.formatSize(latest.sizeBytes())));
        } else {
            storageInfo.setText(R.string.memo_storage_new);
        }
    }

    private void save() {
        titleLayout.setError(null);
        String title = titleInput.getText() == null ? "" : titleInput.getText().toString().trim();
        String content = contentInput.getText() == null ? "" : contentInput.getText().toString();
        if (title.isEmpty()) {
            titleLayout.setError(getString(R.string.memo_title_required));
            titleInput.requestFocus();
            return;
        }
        String savedName = store.save(existingFileName, title, content);
        if (savedName == null) {
            Toast.makeText(this, R.string.memo_save_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, R.string.memo_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}
