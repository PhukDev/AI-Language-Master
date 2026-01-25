package com.example.ailanguagemaster.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * User model representing a user profile with role information.
 * Stored in both Room (local) and Firestore (remote).
 */
@Entity(tableName = "users")
public class User {
    
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";
    
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_LOCKED = "locked";
    
    @PrimaryKey
    @NonNull
    private String uid;
    
    private String email;
    private String displayName;
    private String role; // "user" or "admin"
    private String status; // "active" or "locked"
    private long createdAt;
    private long lastLoginAt;
    private boolean hasCompletedPlacementTest;
    
    public User(@NonNull String uid) {
        this.uid = uid;
        this.role = ROLE_USER;
        this.status = STATUS_ACTIVE;
        this.createdAt = System.currentTimeMillis();
        this.lastLoginAt = System.currentTimeMillis();
        this.hasCompletedPlacementTest = false;
    }
    
    // Default constructor for Room/Firebase
    public User() {}
    
    // Getters and Setters
    @NonNull
    public String getUid() { return uid; }
    public void setUid(@NonNull String uid) { this.uid = uid; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    
    public long getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(long lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    
    public boolean isHasCompletedPlacementTest() { return hasCompletedPlacementTest; }
    public void setHasCompletedPlacementTest(boolean hasCompletedPlacementTest) { 
        this.hasCompletedPlacementTest = hasCompletedPlacementTest; 
    }
    
    // Helper methods
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
    
    public boolean isUser() {
        return ROLE_USER.equals(role);
    }
    
    public boolean isLocked() {
        return STATUS_LOCKED.equals(status);
    }
}
