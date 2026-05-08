package com.tracker.tracker.models;

public class Habit {
    private String id;
    private String userId;
    private String name;
    private String description;
    private int goal;
    private int done;
    private String category;
    private String priority;

    public Habit() {}

    public Habit(String userId, String name, String description, int goal, int done, String category, String priority) {
        this.userId = userId;
        this.name = name;
        this.description = description;
        this.goal = goal;
        this.done = done;
        this.category = category;
        this.priority = priority;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getGoal() { return goal; }
    public void setGoal(int goal) { this.goal = goal; }
    public int getDone() { return done; }
    public void setDone(int done) { this.done = done; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
}
