package com.example.laba2;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.CheckBox;

import java.util.ArrayList;
import java.util.List;

public class TasksAdapter extends RecyclerView.Adapter<TasksAdapter.VH> {
    private List<Task> tasks = new ArrayList<>();
    private Context ctx;
    private OnTaskInteraction listener;

    public interface OnTaskInteraction {
        void onTaskChecked(Task task, boolean isChecked);
        void onTaskLongPressed(Task task);
    }

    public TasksAdapter(Context ctx, OnTaskInteraction listener) {
        this.ctx = ctx;
        this.listener = listener;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Task t = tasks.get(position);
        holder.title.setText(t.getTitle());
        holder.desc.setText(t.getDescription());
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(t.isCompleted());
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onTaskChecked(t, isChecked);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onTaskLongPressed(t);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, desc;
        CheckBox checkBox;
        VH(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.task_title);
            desc = itemView.findViewById(R.id.task_desc);
            checkBox = itemView.findViewById(R.id.task_checkbox);
        }
    }
}

