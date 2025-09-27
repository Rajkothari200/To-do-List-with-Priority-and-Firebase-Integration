package com.example.c030_to_dolist_assignment2;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private List<Task> tasks = new ArrayList<>();
    private final OnTaskClickListener listener;
    private final Context context;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public TaskAdapter(List<Task> tasks, OnTaskClickListener listener) {
        this.tasks = tasks;
        this.listener = listener;
        this.context = null;
    }

    public void setTasks(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
    }

    public Task getTaskAt(int position) {
        if (position >= 0 && position < tasks.size()) {
            return tasks.get(position);
        }
        return null;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.desc.setText(task.getDescription());
        holder.priority.setText(task.getPriority());

        holder.priority.setBackgroundColor(Color.TRANSPARENT);
        holder.priority.setTextColor(Color.BLACK);
        switch (task.getPriority()) {
            case "High":
                holder.priority.setBackgroundColor(Color.parseColor("#FFCDD2"));
                break;
            case "Medium":
                holder.priority.setBackgroundColor(Color.parseColor("#BBDEFB"));
                break;
            case "Low":
                holder.priority.setBackgroundColor(Color.parseColor("#FFF9C4"));
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTaskClick(task);
        });
    }


    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView desc, priority;
        ConstraintLayout layout;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            desc = itemView.findViewById(R.id.taskdesc);
            priority = itemView.findViewById(R.id.taskpriority);
            layout = itemView.findViewById(R.id.taskItemLayout);
        }
    }
}
