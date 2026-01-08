package com.example.smartcampus;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateViewHolder> {

    private List<DateItem> dateList;
    private OnDateClickListener listener;
    private int selectedPosition = -1;

    public interface OnDateClickListener {
        void onDateClick(int position, String dayName);
    }

    public DateAdapter(List<DateItem> dateList, OnDateClickListener listener) {
        this.dateList = dateList;
        this.listener = listener;
    }

    public void setSelectedPosition(int position) {
        int previousPosition = selectedPosition;
        selectedPosition = position;
        notifyItemChanged(previousPosition);
        notifyItemChanged(selectedPosition);
    }

    @NonNull
    @Override
    public DateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_date, parent, false);
        return new DateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DateViewHolder holder, int position) {
        DateItem dateItem = dateList.get(position);
        holder.bind(dateItem, position == selectedPosition);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = holder.getAdapterPosition();
                setSelectedPosition(pos);
                listener.onDateClick(pos, dateItem.getDayName());
            }
        });
    }

    @Override
    public int getItemCount() {
        return dateList.size();
    }

    static class DateViewHolder extends RecyclerView.ViewHolder {
        private CardView cardDate;
        private TextView tvDay, tvDate;

        public DateViewHolder(@NonNull View itemView) {
            super(itemView);
            cardDate = itemView.findViewById(R.id.cardDate);
            tvDay = itemView.findViewById(R.id.tvDay);
            tvDate = itemView.findViewById(R.id.tvDate);
        }

        public void bind(DateItem dateItem, boolean isSelected) {
            tvDay.setText(dateItem.getDayName());
            tvDate.setText(dateItem.getDate());

            if (isSelected) {
                cardDate.setCardBackgroundColor(Color.parseColor("#5E60CE"));
                tvDay.setTextColor(Color.WHITE);
                tvDate.setTextColor(Color.WHITE);
            } else {
                cardDate.setCardBackgroundColor(Color.WHITE);
                tvDay.setTextColor(Color.parseColor("#757575"));
                tvDate.setTextColor(Color.parseColor("#212121"));
            }
        }
    }
}