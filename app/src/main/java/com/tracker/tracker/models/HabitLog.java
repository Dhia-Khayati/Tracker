package com.tracker.tracker.models;

public class HabitLog {
    private String userId;
    private String habitId;
    private String date; // Format: YYYY-MM-DD
    private boolean completed;

    public HabitLog() {}

    public HabitLog(String userId, String habitId, String date, boolean completed) {
        this.userId = userId;
        this.habitId = habitId;
        this.date = date;
        this.completed = completed;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getHabitId() { return habitId; }
    public void setHabitId(String habitId) { this.habitId = habitId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
