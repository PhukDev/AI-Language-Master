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
    
    @PrimaryKey
    @NonNull
    private String uid;
    
    private String email;
    private String displayName;
    private String role; // "user" or "admin"
    private long createdAt;
    private long lastLoginAt;
    
    public User(@NonNull String uid) {
        this.uid = uid;
        this.role = ROLE_USER;
        this.createdAt = System.currentTimeMillis();
        this.lastLoginAt = System.currentTimeMillis();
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
    
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    
    public long getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(long lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    
    // Helper methods
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
    
    public boolean isUser() {
        return ROLE_USER.equals(role);
    }
}
