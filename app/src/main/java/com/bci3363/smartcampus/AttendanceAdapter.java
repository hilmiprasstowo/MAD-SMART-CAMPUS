package com.bci3363.smartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

public class AttendanceAdapter extends ListAdapter<String, AttendanceAdapter.AttendanceViewHolder> {

    public AttendanceAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<String> DIFF_CALLBACK = new DiffUtil.ItemCallback<String>() {
        @Override
        public boolean areItemsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }

        @Override
        public boolean areContentsTheSame(@NonNull String oldItem, @NonNull String newItem) {
            return oldItem.equals(newItem);
        }
    };

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.attendance_list_item, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        String attendanceRecord = getItem(position);
        holder.bind(attendanceRecord);
    }

    static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView attendanceTextView;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            attendanceTextView = itemView.findViewById(R.id.attendance_text);
        }

        public void bind(String text) {
            attendanceTextView.setText(text);
        }
    }
}
