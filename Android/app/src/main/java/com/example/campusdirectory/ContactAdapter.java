package com.example.campusdirectory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

final class ContactAdapter extends ListAdapter<Contact, ContactAdapter.Holder> {
    interface Listener {
        void showContact(Contact contact);
        void showActions(View anchor, Contact contact);
    }

    private static final int[] PORTRAITS = {
            R.drawable.avatar_sage, R.drawable.avatar_amber, R.drawable.avatar_blue
    };
    private static final DiffUtil.ItemCallback<Contact> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(Contact previous, Contact next) {
            return previous.id() == next.id();
        }

        @Override
        public boolean areContentsTheSame(Contact previous, Contact next) {
            return previous.equals(next);
        }
    };

    private final Listener listener;

    ContactAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false));
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        Contact contact = getItem(position);
        holder.name.setText(contact.name());
        holder.phone.setText(contact.phone());
        holder.avatar.setImageResource(PORTRAITS[(int) ((contact.id() - 1) % PORTRAITS.length)]);
        holder.actions.setContentDescription(holder.itemView.getContext()
                .getString(R.string.contact_actions, contact.name()));
        holder.itemView.setOnClickListener(view -> listener.showContact(contact));
        holder.actions.setOnClickListener(view -> listener.showActions(view, contact));
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ImageView avatar;
        final TextView name;
        final TextView phone;
        final View actions;

        Holder(View item) {
            super(item);
            avatar = item.findViewById(R.id.avatar);
            name = item.findViewById(R.id.contact_name);
            phone = item.findViewById(R.id.contact_phone);
            actions = item.findViewById(R.id.contact_actions);
        }
    }
}
