package com.example.campusdirectory;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

final class MemoAdapter extends RecyclerView.Adapter<MemoAdapter.Holder> {
    interface Listener {
        void openMemo(Memo memo);

        void showActions(View anchor, Memo memo);
    }

    private final List<Memo> memos = new ArrayList<>();
    private final Listener listener;

    MemoAdapter(Listener listener) {
        this.listener = listener;
    }

    void submitList(List<Memo> items) {
        memos.clear();
        memos.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_memo, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Memo memo = memos.get(position);
        Context context = holder.itemView.getContext();
        holder.title.setText(memo.title());
        String preview = memo.content().trim();
        holder.preview.setText(preview);
        holder.preview.setVisibility(preview.isEmpty() ? View.GONE : View.VISIBLE);
        holder.meta.setText(context.getString(R.string.memo_meta,
                FileStorageHelper.formatTime(memo.lastModified()),
                FileStorageHelper.formatSize(memo.sizeBytes())));
        holder.actions.setContentDescription(context.getString(R.string.memo_actions, memo.title()));
        holder.itemView.setOnClickListener(view -> listener.openMemo(memo));
        holder.actions.setOnClickListener(view -> listener.showActions(view, memo));
    }

    @Override
    public int getItemCount() {
        return memos.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView preview;
        final TextView meta;
        final ImageButton actions;

        Holder(View item) {
            super(item);
            title = item.findViewById(R.id.memo_title);
            preview = item.findViewById(R.id.memo_preview);
            meta = item.findViewById(R.id.memo_meta);
            actions = item.findViewById(R.id.memo_actions);
        }
    }
}
