package com.example.ailanguagemaster.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.example.ailanguagemaster.data.model.SkillTag;

import java.util.HashMap;
import java.util.Map;

@Entity(tableName = "skill_tags")
public class SkillTagEntity {
    @PrimaryKey
    @NonNull
    private String id;
    private String name;
    private String skillType; // "READING" or "WRITING"
    private double bktWeight;
    private String status; // "active" or "inactive"

    public SkillTagEntity(@NonNull String id, String name, String skillType, double bktWeight, String status) {
        this.id = id;
        this.name = name;
        this.skillType = skillType;
        this.bktWeight = bktWeight;
        this.status = status;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSkillType() { return skillType; }
    public void setSkillType(String skillType) { this.skillType = skillType; }
    public double getBktWeight() { return bktWeight; }
    public void setBktWeight(double bktWeight) { this.bktWeight = bktWeight; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("skillType", skillType);
        map.put("bktWeight", bktWeight);
        map.put("status", status);
        return map;
    }

    public static SkillTagEntity fromModel(SkillTag model) {
        return new SkillTagEntity(
                model.getId(),
                model.getName(),
                model.getSkillType(),
                0.5, // Default BKT weight
                "active"
        );
    }

    public SkillTag toModel() {
        return new SkillTag(id, name, skillType);
    }
}
