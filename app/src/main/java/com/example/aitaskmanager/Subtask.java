package com.example.aitaskmanager;

public class Subtask {
    private int order;
    private String description;
    private String priority;

    public Subtask(int order, String description, String priority) {
        this.order = order;
        this.description = description;
        this.priority = priority;
    }

    public int getOrder() {
        return order;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }
}