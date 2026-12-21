package com.example.lab5;

import jakarta.persistence.*;

@Entity
@Table(name = "sub_tasks")
public class SubTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false)
    private Task task;

    @Column(nullable = false)
    private boolean completed;

    protected SubTask() { }

    public SubTask(String description, Task task) {
        this.description = description;
        this.task = task;
    }

    public Long getId() { return id; }
    public String getDescription() { return description; }
    public Task getTask() { return task; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
