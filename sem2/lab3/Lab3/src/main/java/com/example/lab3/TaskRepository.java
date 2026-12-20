package com.example.lab3;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

@Repository
public class TaskRepository {

    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private final Map<Long, Category> categories = new LinkedHashMap<>();
    private long nextTaskId = 1;
    private long nextCategoryId = 1;

    public synchronized List<Task> getAllTasks() {
        return List.copyOf(tasks.values());
    }

    public synchronized List<Category> getAllCategories() {
        return List.copyOf(categories.values());
    }

    public synchronized Category findCategory(long id) {
        return categories.get(id);
    }

    public synchronized boolean addCategory(String name) {
        for (Category category : categories.values()) {
            if (category.name().equalsIgnoreCase(name)) {
                return false;
            }
        }
        long id = nextCategoryId++;
        categories.put(id, new Category(id, name));
        return true;
    }

    public synchronized void addTask(String title, String description, Category category) {
        long id = nextTaskId++;
        tasks.put(id, new Task(id, title, description, false, category));
    }

    public synchronized void updateStatus(long id, boolean completed) {
        tasks.computeIfPresent(id, (taskId, task) ->
                new Task(taskId, task.title(), task.description(), completed, task.category()));
    }

    public synchronized void deleteTask(long id) {
        tasks.remove(id);
    }
}
