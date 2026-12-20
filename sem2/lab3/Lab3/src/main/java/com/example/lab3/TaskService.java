package com.example.lab3;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> getAllTasks() {
        return repository.getAllTasks();
    }

    public List<Category> getAllCategories() {
        return repository.getAllCategories();
    }

    public void addCategory(String name) {
        String normalizedName = name.strip();
        if (normalizedName.isEmpty() || normalizedName.length() > 80) {
            throw new IllegalArgumentException("Введите название категории длиной от 1 до 80 символов.");
        }
        if (!repository.addCategory(normalizedName)) {
            throw new IllegalArgumentException("Категория с таким названием уже есть.");
        }
    }

    public void addTask(String title, String description, Long categoryId) {
        String normalizedTitle = title.strip();
        if (normalizedTitle.isEmpty() || normalizedTitle.length() > 120) {
            throw new IllegalArgumentException("Введите название задачи длиной от 1 до 120 символов.");
        }

        Category category = null;
        if (categoryId != null) {
            category = repository.findCategory(categoryId);
            if (category == null) {
                throw new IllegalArgumentException("Выберите существующую категорию.");
            }
        }
        repository.addTask(normalizedTitle, description.strip(), category);
    }

    public void updateStatus(long id, boolean completed) {
        repository.updateStatus(id, completed);
    }

    public void deleteTask(long id) {
        repository.deleteTask(id);
    }
}
