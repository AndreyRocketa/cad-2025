package com.example.lab5;

public enum Priority {
    LOW("Низкий"), NORMAL("Обычный"), HIGH("Высокий");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
