package com.example.ailanguagemaster.data.model;

import java.util.HashMap;
import java.util.Map;

public class SkillTag {
    private String id;
    private String name;
    private String skillType; // "READING" or "WRITING"

    public SkillTag() {}

    public SkillTag(String id, String name, String skillType) {
        this.id = id;
        this.name = name;
        this.skillType = skillType;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSkillType() { return skillType; }
    public void setSkillType(String skillType) { this.skillType = skillType; }
}
