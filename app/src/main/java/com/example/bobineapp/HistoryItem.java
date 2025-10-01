package com.example.bobineapp;

public class HistoryItem {
    private String action;
    private String details;
    private String timestamp;

    public HistoryItem(String action, String details, String timestamp) {
        this.action = action;
        this.details = details;
        this.timestamp = timestamp;
    }

    public String getAction() { return action; }
    public String getDetails() { return details; }
    public String getTimestamp() { return timestamp; }

    public void setAction(String action) { this.action = action; }
    public void setDetails(String details) { this.details = details; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return timestamp + " - " + action + ": " + details;
    }
}