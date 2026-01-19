package com.example.ailanguagemaster.data.model;

import com.google.firebase.Timestamp;

public class Mastery {
    private String userId;
    private String skillTagId;
    private double probability;
    private Timestamp lastUpdated;

    public Mastery() {}

    public Mastery(String userId, String skillTagId, double probability, Timestamp lastUpdated) {
        this.userId = userId;
        this.skillTagId = skillTagId;
        this.probability = probability;
        this.lastUpdated = lastUpdated;
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getSkillTagId() { return skillTagId; }
    public void setSkillTagId(String skillTagId) { this.skillTagId = skillTagId; }
    public double getProbability() { return probability; }
    public void setProbability(double probability) { this.probability = probability; }
    public Timestamp getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Timestamp lastUpdated) { this.lastUpdated = lastUpdated; }
}
