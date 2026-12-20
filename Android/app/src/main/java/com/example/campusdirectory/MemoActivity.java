package com.example.campusdirectory;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class MemoActivity extends AppCompatActivity implements MemoAdapter.Listener {
    private MemoStore store;
    private MemoAdapter adapter;
    private View root;
    private View addButton;
    private View empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memo);

        root = findViewById(R.id.memo_root);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(view -> finish());

        addButton = findViewById(R.id.add_memo);
        addButton.setOnClickListener(view -> startActivity(MemoEditActivity.create(this)));

        store = new MemoStore(this);
        store.seedIfNeeded();

        empty = findViewById(R.id.empty_memos);
        RecyclerView list = findViewById(R.id.memo_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MemoAdapter(this);
        list.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadMemos();
    }

    private void reloadMemos() {
        List<Memo> memos = store.list();
        adapter.submitList(memos);
        empty.setVisibility(memos.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showMessage(CharSequence text) {
        Snackbar.make(root, text, Snackbar.LENGTH_SHORT)
                .setAnchorView(addButton)
                .show();
    }

    @Override
    public void openMemo(Memo memo) {
        startActivity(MemoEditActivity.edit(this, memo.fileName()));
    }

    @Override
    public void showActions(View anchor, Memo memo) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.inflate(R.menu.memo_actions);
        menu.setOnMenuItemClickListener(item -> handleAction(item.getItemId(), memo));
        menu.show();
    }

    private boolean handleAction(int action, Memo memo) {
        if (action == R.id.edit_memo) {
            openMemo(memo);
        } else if (action == R.id.share_memo) {
            String details = memo.content().isEmpty()
                    ? memo.title()
                    : memo.title() + "\n\n" + memo.content();
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, details);
            try {
                startActivity(Intent.createChooser(send, getString(R.string.share_memo)));
            } catch (ActivityNotFoundException ignored) {
                showMessage(getString(R.string.no_handler));
            }
        } else if (action == R.id.delete_memo) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.delete_memo)
                    .setMessage(getString(R.string.confirm_delete, memo.title()))
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        if (store.delete(memo.fileName())) {
                            reloadMemos();
                        }
                    }).show();
        } else {
            return false;
        }
        return true;
    }
}
