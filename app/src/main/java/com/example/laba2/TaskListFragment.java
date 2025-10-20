package com.example.laba2;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.laba2.db.DBHelper;

import java.util.List;

public class TaskListFragment extends Fragment implements TasksAdapter.OnTaskInteraction {
    private RecyclerView recycler;
    private TextView emptyView;
    private DBHelper db;
    private TasksAdapter adapter;

    public TaskListFragment() {}

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        db = new DBHelper(context);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_task_list, container, false);
        recycler = v.findViewById(R.id.recycler);
        emptyView = v.findViewById(R.id.empty_view);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TasksAdapter(getContext(), this);
        recycler.setAdapter(adapter);
        loadTasks();
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        try {
            List<Task> tasks = db.getAllTasks();
            adapter.setTasks(tasks);
            emptyView.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Ошибка при загрузке задач", Toast.LENGTH_LONG).show();
        }
    }


    @Override
    public void onTaskChecked(Task task, boolean isChecked) {
        boolean ok = db.updateTaskStatus(task.getId(), isChecked);
        if (!ok) {
            Toast.makeText(getContext(), "Не удалось обновить статус", Toast.LENGTH_SHORT).show();
        } else {
            task.setCompleted(isChecked);
        }
    }

    @Override
    public void onTaskLongPressed(Task task) {
        new AlertDialog.Builder(getContext())
                .setTitle("Удалить задачу")
                .setMessage("Удалить задачу \"" + task.getTitle() + "\"?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (dialog, which) -> {
                    boolean ok = db.deleteTask(task.getId());
                    if (ok) {
                        Toast.makeText(getContext(), "Задача удалена", Toast.LENGTH_SHORT).show();
                        loadTasks();
                    } else {
                        Toast.makeText(getContext(), "Не удалось удалить задачу", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
