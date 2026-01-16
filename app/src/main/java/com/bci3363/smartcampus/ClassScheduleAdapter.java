package com.bci3363.smartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ClassScheduleAdapter extends RecyclerView.Adapter<ClassScheduleAdapter.ClassViewHolder> {

    private List<ClassScheduleItem> classList;

    public ClassScheduleAdapter(List<ClassScheduleItem> classList) {
        this.classList = classList;
    }

    @NonNull
    @Override
    public ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_class_schedule, parent, false);
        return new ClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClassViewHolder holder, int position) {
        ClassScheduleItem classItem = classList.get(position);
        holder.bind(classItem);
    }

    @Override
    public int getItemCount() {
        return classList.size();
    }

    static class ClassViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTime, tvCourseName, tvLocation;

        public ClassViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvCourseName = itemView.findViewById(R.id.tvCourseName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
        }

        public void bind(ClassScheduleItem classItem) {
            tvTime.setText(classItem.getTime());
            tvCourseName.setText(classItem.getCourseName());
            tvLocation.setText(classItem.getLocation());
        }
    }
}