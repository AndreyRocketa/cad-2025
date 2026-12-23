package com.example.lab6;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;
import java.util.function.Consumer;

final class TaskAdapter extends ListAdapter<Task, TaskAdapter.Holder> {
    private final Consumer<Task> onSelect;

    TaskAdapter(Consumer<Task> onSelect) {
        super(new DiffUtil.ItemCallback<Task>() {
            @Override
            public boolean areItemsTheSame(@NonNull Task oldTask, @NonNull Task newTask) {
                return oldTask.id == newTask.id;
            }

            @Override
            public boolean areContentsTheSame(@NonNull Task oldTask, @NonNull Task newTask) {
                return oldTask.completed == newTask.completed
                        && Objects.equals(oldTask.title, newTask.title)
                        && Objects.equals(oldTask.description, newTask.description)
                        && Objects.equals(oldTask.category, newTask.category)
                        && Objects.equals(oldTask.priority, newTask.priority)
                        && Objects.equals(oldTask.owner, newTask.owner)
                        && Objects.equals(oldTask.createdAt, newTask.createdAt)
                        && Objects.equals(oldTask.subtasks, newTask.subtasks);
            }
        });
        this.onSelect = onSelect;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Context context = holder.itemView.getContext();
        Task task = getItem(position);
        holder.title.setText(textOr(context, task.title, R.string.unknown));
        boolean hasDescription = task.description != null && !task.description.trim().isEmpty();
        holder.description.setVisibility(hasDescription ? View.VISIBLE : View.GONE);
        holder.description.setText(task.description);
        holder.metadata.setText(context.getString(R.string.metadata,
                textOr(context, task.category, R.string.no_category), context.getString(priorityLabel(task.priority))));
        holder.status.setText(task.completed ? R.string.done : R.string.pending);
        holder.status.setTextColor(context.getColor(task.completed ? R.color.primary : R.color.pending_ink));
        holder.status.setBackgroundTintList(ColorStateList.valueOf(
                context.getColor(task.completed ? R.color.done_bg : R.color.pending_bg)));
        holder.itemView.setOnClickListener(view -> onSelect.accept(task));
    }

    static String textOr(Context context, String input, int fallback) {
        return input == null || input.trim().isEmpty() ? context.getString(fallback) : input;
    }

    static int priorityLabel(String priority) {
        if ("HIGH".equals(priority)) {
            return R.string.priority_high;
        }
        if ("LOW".equals(priority)) {
            return R.string.priority_low;
        }
        return "NORMAL".equals(priority) ? R.string.priority_normal : R.string.unknown;
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView description;
        final TextView metadata;
        final TextView status;

        Holder(View view) {
            super(view);
            title = view.findViewById(R.id.taskTitle);
            description = view.findViewById(R.id.taskDescription);
            metadata = view.findViewById(R.id.taskMeta);
            status = view.findViewById(R.id.taskStatus);
        }
    }
}
