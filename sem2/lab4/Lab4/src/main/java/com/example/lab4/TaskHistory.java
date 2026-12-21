package com.example.lab4;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "task_history")
public class TaskHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant changedAt;

    @Column(columnDefinition = "text")
    private String oldState;

    @Column(nullable = false, columnDefinition = "text")
    private String newState;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false)
    private Task task;

    protected TaskHistory() { }

    public TaskHistory(Instant changedAt, String oldState, String newState, Task task) {
        this.changedAt = changedAt;
        this.oldState = oldState;
        this.newState = newState;
        this.task = task;
    }

    public Long getId() { return id; }
    public Instant getChangedAt() { return changedAt; }
    public String getOldState() { return oldState; }
    public String getNewState() { return newState; }
    public Task getTask() { return task; }
}
