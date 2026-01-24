package com.example.ailanguagemaster.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.HashMap;
import java.util.Map;

@Entity(tableName = "exercises")
public class ExerciseEntity {
    @PrimaryKey
    @NonNull
    private String id;
    private String title;
    private String content;
    private String type;
    private String skillTagIds; // JSON string for list of IDs
    private String questionsJson; // JSON string for List<Question>

    public ExerciseEntity(@NonNull String id, String title, String content, String type, String skillTagIds, String questionsJson) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.type = type;
        this.skillTagIds = skillTagIds;
        this.questionsJson = questionsJson;
    }

    // Default constructor for Room
    public ExerciseEntity() {}

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSkillTagIds() { return skillTagIds; }
    public void setSkillTagIds(String skillTagIds) { this.skillTagIds = skillTagIds; }
    public String getQuestionsJson() { return questionsJson; }
    public void setQuestionsJson(String questionsJson) { this.questionsJson = questionsJson; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("title", title);
        map.put("content", content);
        map.put("type", type);
        map.put("skillTagIds", skillTagIds);
        map.put("questionsJson", questionsJson);
        return map;
    }
}
