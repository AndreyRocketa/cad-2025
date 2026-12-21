package com.example.lab5;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {
    private final TaskRepository tasks;
    private final CategoryRepository categories;
    private final SubTaskRepository subtasks;
    private final AppUserRepository users;
    private final TaskHistoryRepository history;

    public TaskService(TaskRepository tasks, CategoryRepository categories, SubTaskRepository subtasks,
                       AppUserRepository users, TaskHistoryRepository history) {
        this.tasks = tasks;
        this.categories = categories;
        this.subtasks = subtasks;
        this.users = users;
        this.history = history;
    }

    public record TaskView(Task task, List<SubTask> subtasks) { }

    @Transactional(readOnly = true)
    public List<TaskView> listTasks() {
        return tasks.findByDeletedFalseOrderByIdAsc().stream()
                .map(task -> new TaskView(task, subtasks.findByTaskIdOrderByIdAsc(task.getId())))
                .toList();
    }

    public List<Category> listCategories() {
        return categories.findAllByOrderByIdAsc();
    }

    @Transactional
    public void addCategory(String input) {
        String name = required(input, 80, "Название категории");
        String key = name.toLowerCase(Locale.ROOT);
        if (categories.existsByNameKey(key)) {
            throw new IllegalArgumentException("Такая категория уже существует.");
        }
        categories.saveAndFlush(new Category(name, key));
    }

    @Transactional
    public void addTask(String title, String description, Priority priority, Long categoryId, String username) {
        Category category = categoryId == null ? null : categories.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена."));
        AppUser owner = users.findByUsername(username).orElseThrow();
        Task task = tasks.save(new Task(required(title, 120, "Название задачи"), description.strip(),
                Instant.now(), priority, category, owner));
        recordChange(task, null);
    }

    @Transactional
    public void setCompleted(long id, boolean completed) {
        Task task = activeTask(id);
        String old = snapshot(task);
        task.setCompleted(completed);
        recordChange(task, old);
    }

    @Transactional
    public void delete(long id) {
        Task task = activeTask(id);
        String old = snapshot(task);
        task.setDeleted(true);
        recordChange(task, old);
    }

    @Transactional
    public void addSubtask(long taskId, String description) {
        Task task = activeTask(taskId);
        String old = snapshot(task);
        subtasks.save(new SubTask(required(description, 500, "Описание подзадачи"), task));
        recordChange(task, old);
    }

    @Transactional
    public void setSubtaskCompleted(long taskId, long subtaskId, boolean completed) {
        Task task = activeTask(taskId);
        SubTask subtask = subtasks.findById(subtaskId)
                .filter(item -> item.getTask().getId().equals(task.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Подзадача не найдена."));
        String old = snapshot(task);
        subtask.setCompleted(completed);
        recordChange(task, old);
    }

    public List<TaskHistory> history(long id) {
        return history.findByTaskIdOrderByIdDesc(id);
    }

    public List<Long> taskIdsWithHistory() {
        return tasks.findAll(Sort.by("id")).stream().map(Task::getId).toList();
    }

    private Task activeTask(long id) {
        return tasks.findByIdAndDeletedFalse(id).orElseThrow(() -> new IllegalArgumentException("Задача не найдена."));
    }

    private void recordChange(Task task, String oldState) {
        String newState = snapshot(task);
        if (!newState.equals(oldState)) {
            history.save(new TaskHistory(Instant.now(), oldState, newState, task));
        }
    }

    private String snapshot(Task task) {
        StringBuilder state = new StringBuilder()
                .append("Название: ").append(task.getTitle()).append("\nОписание: ").append(task.getDescription())
                .append("\nПриоритет: ").append(task.getPriority().getLabel())
                .append("\nКатегория: ").append(task.getCategory() == null ? "Без категории" : task.getCategory().getName())
                .append("\nАвтор: ").append(task.getOwner().getUsername())
                .append("\nСоздана: ").append(task.getCreatedAt())
                .append("\nСтатус: ").append(task.isCompleted() ? "Выполнена" : "К выполнению")
                .append("\nУдалена: ").append(task.isDeleted() ? "Да" : "Нет");
        for (SubTask subtask : subtasks.findByTaskIdOrderByIdAsc(task.getId())) {
            state.append("\nПодзадача #").append(subtask.getId()).append(": ")
                    .append(subtask.getDescription()).append(subtask.isCompleted() ? " [выполнена]" : " [к выполнению]");
        }
        return state.toString();
    }

    private static String required(String input, int maxLength, String label) {
        String value = input.strip();
        if (value.isEmpty() || value.length() > maxLength) {
            throw new IllegalArgumentException(label + " должно содержать от 1 до " + maxLength + " символов.");
        }
        return value;
    }
}
