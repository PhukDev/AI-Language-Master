package com.example.ailanguagemaster.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SkillTagDao {
    @Query("SELECT * FROM skill_tags ORDER BY name ASC")
    LiveData<List<SkillTagEntity>> getAllSkillTags();

    @Query("SELECT * FROM skill_tags WHERE skillType = :type ORDER BY name ASC")
    LiveData<List<SkillTagEntity>> getSkillTagsByType(String type);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSkillTag(SkillTagEntity skillTag);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSkillTags(List<SkillTagEntity> skillTags);

    @Update
    void updateSkillTag(SkillTagEntity skillTag);

    @Delete
    void deleteSkillTag(SkillTagEntity skillTag);

    @Query("DELETE FROM skill_tags")
    void deleteAllSkillTags();

    @Query("SELECT * FROM skill_tags WHERE id = :id")
    SkillTagEntity getSkillTagById(String id);
}
