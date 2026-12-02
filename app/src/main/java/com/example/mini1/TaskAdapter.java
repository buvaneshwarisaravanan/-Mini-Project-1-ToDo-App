package com.example.mini1;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private ArrayList<Task> taskList;
    private Runnable saveTasks;

    public TaskAdapter(ArrayList<Task> taskList, Runnable saveTasks) {
        this.taskList = taskList;
        this.saveTasks = saveTasks;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_item, parent, false);

        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {

        Task task = taskList.get(position);

        holder.taskCheckBox.setText(task.getTitle());
        holder.taskCheckBox.setChecked(task.isCompleted());

        if (task.isCompleted()) {
            holder.taskCheckBox.setPaintFlags(
                    holder.taskCheckBox.getPaintFlags()
                            | Paint.STRIKE_THRU_TEXT_FLAG
            );
        } else {
            holder.taskCheckBox.setPaintFlags(
                    holder.taskCheckBox.getPaintFlags()
                            & (~Paint.STRIKE_THRU_TEXT_FLAG)
            );
        }

        holder.taskCheckBox.setOnClickListener(v -> {

            task.setCompleted(holder.taskCheckBox.isChecked());

            if (task.isCompleted()) {
                holder.taskCheckBox.setPaintFlags(
                        holder.taskCheckBox.getPaintFlags()
                                | Paint.STRIKE_THRU_TEXT_FLAG
                );
            } else {
                holder.taskCheckBox.setPaintFlags(
                        holder.taskCheckBox.getPaintFlags()
                                & (~Paint.STRIKE_THRU_TEXT_FLAG)
                );
            }

            saveTasks.run();
        });

        holder.deleteButton.setOnClickListener(v -> {

            int currentPosition = holder.getAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION) {
                taskList.remove(currentPosition);
                notifyItemRemoved(currentPosition);
                saveTasks.run();
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {

        CheckBox taskCheckBox;
        Button deleteButton;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);

            taskCheckBox = itemView.findViewById(R.id.taskCheckBox);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}