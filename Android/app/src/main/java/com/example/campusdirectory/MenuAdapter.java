package com.example.campusdirectory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

final class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.Holder> {
    record Entry(int label, int icon, Runnable action) {
    }

    private final List<Entry> entries;

    MenuAdapter(List<Entry> entries) {
        this.entries = entries;
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shortcut, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        Entry entry = entries.get(position);
        holder.icon.setImageResource(entry.icon());
        holder.label.setText(entry.label());
        holder.itemView.setOnClickListener(view -> entry.action().run());
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView label;

        Holder(View item) {
            super(item);
            icon = item.findViewById(R.id.shortcut_icon);
            label = item.findViewById(R.id.shortcut_label);
        }
    }
}
