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

final class UserAdapter extends RecyclerView.Adapter<UserAdapter.Holder> {
    interface Listener {
        void editUser(UserAccount user);

        void showActions(View anchor, UserAccount user);
    }

    private final List<UserAccount> users = new ArrayList<>();
    private final Listener listener;

    UserAdapter(Listener listener) {
        this.listener = listener;
    }

    void submitList(List<UserAccount> items) {
        users.clear();
        users.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        UserAccount user = users.get(position);
        Context context = holder.itemView.getContext();

        int avatarRes = switch (user.role()) {
            case "教师" -> R.drawable.avatar_amber;
            case "管理员" -> R.drawable.avatar_sage;
            default -> R.drawable.avatar_blue;
        };
        holder.avatar.setImageResource(avatarRes);
        holder.name.setText(user.username());

        String phone = user.phone().isEmpty() ? context.getString(R.string.user_detail_empty) : user.phone();
        holder.subtitle.setText(context.getString(R.string.user_subtitle, user.role(), phone));

        if (user.email().isEmpty()) {
            holder.email.setVisibility(View.GONE);
        } else {
            holder.email.setVisibility(View.VISIBLE);
            holder.email.setText(user.email());
        }

        holder.actions.setContentDescription(context.getString(R.string.user_actions, user.username()));
        holder.itemView.setOnClickListener(view -> listener.editUser(user));
        holder.actions.setOnClickListener(view -> listener.showActions(view, user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ImageView avatar;
        final TextView name;
        final TextView subtitle;
        final TextView email;
        final ImageButton actions;

        Holder(View item) {
            super(item);
            avatar = item.findViewById(R.id.user_avatar);
            name = item.findViewById(R.id.user_name);
            subtitle = item.findViewById(R.id.user_subtitle);
            email = item.findViewById(R.id.user_email);
            actions = item.findViewById(R.id.user_actions);
        }
    }
}
