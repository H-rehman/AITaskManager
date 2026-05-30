package com.example.aitaskmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SubtasksAdapter extends RecyclerView.Adapter<SubtasksAdapter.ViewHolder> {

    private List<Subtask> subtasks;

    public SubtasksAdapter(List<Subtask> subtasks) {
        this.subtasks = subtasks;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subtask, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Subtask subtask = subtasks.get(position);
        holder.orderText.setText(subtask.getOrder() + ".");
        holder.subtaskDescription.setText(subtask.getDescription());

        String priority = subtask.getPriority();
        if (priority.equals("HIGH")) {
            holder.priorityBadge.setText("HIGH PRIORITY");
            holder.priorityBadge.setBackgroundColor(
                    holder.itemView.getContext().getColor(android.R.color.holo_red_light));
        } else if (priority.equals("MEDIUM")) {
            holder.priorityBadge.setText("MEDIUM PRIORITY");
            holder.priorityBadge.setBackgroundColor(
                    holder.itemView.getContext().getColor(android.R.color.holo_orange_light));
        } else {
            holder.priorityBadge.setText("LOW PRIORITY");
            holder.priorityBadge.setBackgroundColor(
                    holder.itemView.getContext().getColor(android.R.color.holo_green_light));
        }
    }

    @Override
    public int getItemCount() {
        return subtasks.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView orderText, subtaskDescription, priorityBadge;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            orderText = itemView.findViewById(R.id.orderText);
            subtaskDescription = itemView.findViewById(R.id.subtaskDescription);
            priorityBadge = itemView.findViewById(R.id.priorityBadge);
        }
    }
}