package com.example.lab6;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TaskManagerActivity extends NetworkActivity {
    private final DateTimeFormatter date = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());
    private ApiClient.Session session;
    private TaskAdapter adapter;
    private TextView status;
    private Button refresh;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        session = ApiClient.session();
        if (session == null) {
            openLogin(false);
            return;
        }
        setContentView(R.layout.activity_task_manager);
        fitScreen(findViewById(R.id.screen));
        ((TextView) findViewById(R.id.sessionLabel)).setText(getString(R.string.session_line,
                session.account.username, getString(roleLabel(session.account.role))));
        status = findViewById(R.id.listStatus);
        refresh = findViewById(R.id.refresh);
        refresh.setOnClickListener(v -> loadTasks());
        findViewById(R.id.logout).setOnClickListener(v -> openLogin(false));
        RecyclerView tasks = findViewById(R.id.tasks);
        tasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this::showDetails);
        tasks.setAdapter(adapter);
        loadTasks();
    }

    private void loadTasks() {
        refresh.setEnabled(false);
        status.setTextColor(getColor(R.color.muted));
        status.setText(R.string.loading);
        request(session.api::listTasks, this::showTasks, error -> {
            refresh.setEnabled(true);
            if (error instanceof ApiClient.HttpFailure failure && failure.status == 401) {
                openLogin(true);
                return;
            }
            status.setTextColor(getColor(R.color.error));
            status.setText(errorMessage(error));
        });
    }

    private void showTasks(List<Task> tasks) {
        adapter.submitList(tasks);
        refresh.setEnabled(true);
        status.setText(tasks.isEmpty() ? getString(R.string.empty)
                : getResources().getQuantityString(R.plurals.task_count, tasks.size(), tasks.size()));
    }

    private void showDetails(Task task) {
        StringBuilder message = new StringBuilder(getString(R.string.details,
                TaskAdapter.textOr(this, task.owner, R.string.unknown), localDate(task.createdAt),
                TaskAdapter.textOr(this, task.category, R.string.no_category),
                getString(TaskAdapter.priorityLabel(task.priority)),
                getString(task.completed ? R.string.done : R.string.pending),
                TaskAdapter.textOr(this, task.description, R.string.no_description)));
        if (task.subtasks != null && !task.subtasks.isEmpty()) {
            message.append("\n\n").append(getString(R.string.subtasks));
            for (Task.Subtask subtask : task.subtasks) {
                message.append(subtask.completed ? "\n✓ " : "\n○ ").append(subtask.description);
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(TaskAdapter.textOr(this, task.title, R.string.unknown))
                .setMessage(message.toString()).setPositiveButton(R.string.close, null).show();
    }

    private String localDate(String instant) {
        if (instant == null || instant.trim().isEmpty()) {
            return getString(R.string.unknown);
        }
        try {
            return date.format(Instant.parse(instant));
        } catch (DateTimeParseException ignored) {
            return instant;
        }
    }

    private int roleLabel(String role) {
        return switch (role) {
            case "MODERATOR" -> R.string.role_moderator;
            case "CATEGORY_MANAGER" -> R.string.role_category_manager;
            default -> R.string.role_user;
        };
    }

    private void openLogin(boolean expired) {
        ApiClient.setSession(null);
        startActivity(new Intent(this, LoginActivity.class).putExtra("expired", expired));
        finish();
    }
}
