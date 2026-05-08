package com.tracker.tracker.models;

public class AiAdvice {
    private String userId;
    private String message;
    private String date;

    public AiAdvice() {}

    public AiAdvice(String userId, String message, String date) {
        this.userId = userId;
        this.message = message;
        this.date = date;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
