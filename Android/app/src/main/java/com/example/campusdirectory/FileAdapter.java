package com.example.campusdirectory;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

final class FileAdapter extends RecyclerView.Adapter<FileAdapter.Holder> {
    interface Listener {
        void openItem(FileItem item);

        void showActions(View anchor, FileItem item);
    }

    private final List<FileItem> items = new ArrayList<>();
    private final Listener listener;

    FileAdapter(Listener listener) {
        this.listener = listener;
    }

    void submitList(List<FileItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_file, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        FileItem item = items.get(position);
        Context context = holder.itemView.getContext();

        if (item.directory()) {
            holder.icon.setImageResource(R.drawable.ic_folder);
            holder.meta.setText(item.childCount() >= 0
                    ? context.getString(R.string.folder_item_count, item.childCount())
                    : context.getString(R.string.folder_label));
        } else {
            holder.icon.setImageResource(FileStorageHelper.isTextFile(item.file())
                    ? R.drawable.ic_file_text
                    : R.drawable.ic_file_generic);
            holder.meta.setText(context.getString(R.string.file_meta,
                    FileStorageHelper.formatSize(item.sizeBytes()),
                    FileStorageHelper.formatTime(item.lastModified())));
        }

        holder.name.setText(item.name());
        holder.actions.setContentDescription(context.getString(R.string.file_actions, item.name()));
        holder.itemView.setOnClickListener(view -> listener.openItem(item));
        holder.actions.setOnClickListener(view -> listener.showActions(view, item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView meta;
        final ImageButton actions;

        Holder(View item) {
            super(item);
            icon = item.findViewById(R.id.file_icon);
            name = item.findViewById(R.id.file_name);
            meta = item.findViewById(R.id.file_meta);
            actions = item.findViewById(R.id.file_actions);
        }
    }
}
