package com.example.c030_to_dolist_assignment2;

public class Task {
    private String id;
    private String description;
    private String priority;
    private int priorityValue;

    public Task() {}

    public Task(String id, String description, String priority, int priorityValue) {
        this.id = id;
        this.description = description;
        this.priority = priority;
        this.priorityValue = priorityValue;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public int getPriorityValue() { return priorityValue; }

    public void setId(String id) { this.id = id; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setPriorityValue(int priorityValue) { this.priorityValue = priorityValue; }
}


