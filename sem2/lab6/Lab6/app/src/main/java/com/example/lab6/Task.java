package com.example.lab6;

import java.util.List;

final class Task {
    long id;
    String title;
    String description;
    boolean completed;
    String createdAt;
    String priority;
    String category;
    String owner;
    List<Subtask> subtasks;

    static final class Subtask {
        String description;
        boolean completed;
    }
}
