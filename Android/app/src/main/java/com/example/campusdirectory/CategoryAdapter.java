package com.example.campusdirectory;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

final class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.Holder> {
    interface Listener {
        void onCategorySelected(DirectoryCategory category);
    }

    private final List<DirectoryCategory> categories = new ArrayList<>();
    private final Listener listener;
    private DirectoryCategory selected;

    CategoryAdapter(Listener listener) {
        this.listener = listener;
    }

    void submitCategories(List<DirectoryCategory> items, DirectoryCategory selectedCategory) {
        categories.clear();
        categories.addAll(items);
        selected = selectedCategory;
        notifyDataSetChanged();
    }

    void setSelected(DirectoryCategory category) {
        int oldIndex = categories.indexOf(selected);
        selected = category;
        int newIndex = categories.indexOf(selected);
        if (oldIndex >= 0) notifyItemChanged(oldIndex);
        if (newIndex >= 0 && newIndex != oldIndex) notifyItemChanged(newIndex);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new Holder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        DirectoryCategory category = categories.get(position);
        boolean isSelected = category == selected;
        int primary = holder.button.getContext().getColor(R.color.primary);
        int surface = holder.button.getContext().getColor(R.color.surface);
        holder.button.setText(category.label);
        holder.button.setTextColor(isSelected ? surface : primary);
        holder.button.setBackgroundTintList(ColorStateList.valueOf(isSelected ? primary : surface));
        holder.button.setStrokeColor(ColorStateList.valueOf(primary));
        holder.button.setContentDescription(holder.button.getContext().getString(category.label));
        holder.button.setSelected(isSelected);
        holder.button.setOnClickListener(view -> listener.onCategorySelected(category));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final MaterialButton button;

        Holder(View itemView) {
            super(itemView);
            button = (MaterialButton) itemView;
        }
    }
}
