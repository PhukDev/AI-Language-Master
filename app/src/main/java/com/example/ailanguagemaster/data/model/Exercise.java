package com.example.ailanguagemaster.data.model;

import java.util.List;

public class Exercise {
    public enum Type { READING, WRITING }

    private String id;
    private String title;
    private String content;
    private Type type;
    private List<String> skillTagIds;

    public Exercise() {}

    public Exercise(String id, String title, String content, Type type, List<String> skillTagIds) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.type = type;
        this.skillTagIds = skillTagIds;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public List<String> getSkillTagIds() { return skillTagIds; }
    public void setSkillTagIds(List<String> skillTagIds) { this.skillTagIds = skillTagIds; }
}
