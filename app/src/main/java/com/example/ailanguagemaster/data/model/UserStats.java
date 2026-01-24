package com.example.ailanguagemaster.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_stats")
public class UserStats {
    @PrimaryKey
    @NonNull
    private String userId; // "guest" or Firebase UID
    
    private int totalExercises;
    private double totalHours;
    private int accuracy; // 0-100
    private int dailyGoal; // e.g., 5 exercises
    private int completedToday;
    private long lastActiveTimestamp;
    private int currentStreak;
    private boolean isSynced;
    private long lastUpdated;

    public UserStats(@NonNull String userId) {
        this.userId = userId;
        this.totalExercises = 0;
        this.totalHours = 0.0;
        this.accuracy = 0;
        this.dailyGoal = 5;
        this.completedToday = 0;
        this.lastActiveTimestamp = System.currentTimeMillis();
        this.currentStreak = 0;
        this.isSynced = false;
        this.lastUpdated = System.currentTimeMillis();
    }

    // Default constructor for Room/Firebase
    public UserStats() {}

    // Getters and Setters
    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    public int getTotalExercises() { return totalExercises; }
    public void setTotalExercises(int totalExercises) { this.totalExercises = totalExercises; }

    public double getTotalHours() { return totalHours; }
    public void setTotalHours(double totalHours) { this.totalHours = totalHours; }

    public int getAccuracy() { return accuracy; }
    public void setAccuracy(int accuracy) { this.accuracy = accuracy; }

    public int getDailyGoal() { return dailyGoal; }
    public void setDailyGoal(int dailyGoal) { this.dailyGoal = dailyGoal; }

    public int getCompletedToday() { return completedToday; }
    public void setCompletedToday(int completedToday) { this.completedToday = completedToday; }

    public long getLastActiveTimestamp() { return lastActiveTimestamp; }
    public void setLastActiveTimestamp(long lastActiveTimestamp) { this.lastActiveTimestamp = lastActiveTimestamp; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public boolean isSynced() { return isSynced; }
    public void setSynced(boolean synced) { isSynced = synced; }

    public long getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(long lastUpdated) { this.lastUpdated = lastUpdated; }
}
