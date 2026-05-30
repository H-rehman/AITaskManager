package com.example.aitaskmanager;

import java.util.List;

public class AIResponse {
    private List<Subtask> subtasks;
    private String message;

    // Getter methods
    public List<Subtask> getSubtasks() {
        return subtasks;
    }

    public String getMessage() {
        return message;
    }

    // Setter methods (ADD THESE - they were missing)
    public void setSubtasks(List<Subtask> subtasks) {
        this.subtasks = subtasks;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}