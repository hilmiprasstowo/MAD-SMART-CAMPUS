package com.bci3363.smartcampus;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LostFoundAdapter extends RecyclerView.Adapter<LostFoundAdapter.ViewHolder> {

    private List<LostItem> lostItems;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public LostFoundAdapter(List<LostItem> lostItems, OnItemClickListener listener) {
        this.lostItems = lostItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lost_found, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LostItem item = lostItems.get(position);
        holder.itemName.setText(item.getName());
        holder.itemDate.setText(item.getDate());
        holder.itemLocation.setText(item.getLocation());

        if (item.getImageUri() != null && !item.getImageUri().isEmpty()) {
            if (item.getImageUri().startsWith("android.resource://")) {
                holder.itemImage.setImageResource(Integer.parseInt(item.getImageUri().substring(item.getImageUri().lastIndexOf("/") + 1)));
            } else {
                holder.itemImage.setImageURI(Uri.parse(item.getImageUri()));
            }
        }

        holder.contactButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return lostItems.size();
    }

    public void filterList(List<LostItem> filteredList) {
        lostItems = filteredList;
        notifyDataSetChanged();
    }

    public LostItem getItem(int position) {
        return lostItems.get(position);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView itemImage;
        TextView itemName;
        TextView itemDate;
        TextView itemLocation;
        Button contactButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.item_image);
            itemName = itemView.findViewById(R.id.item_name);
            itemDate = itemView.findViewById(R.id.item_date);
            itemLocation = itemView.findViewById(R.id.item_location);
            contactButton = itemView.findViewById(R.id.contact_button);
        }
    }
}