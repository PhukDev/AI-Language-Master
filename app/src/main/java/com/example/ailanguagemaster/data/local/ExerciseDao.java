package com.example.ailanguagemaster.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ExerciseDao {
    @Query("SELECT * FROM exercises WHERE type = :type")
    List<ExerciseEntity> getExercisesByType(String type);

    @Query("SELECT * FROM exercises WHERE id = :id")
    ExerciseEntity getExerciseById(String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertExercises(List<ExerciseEntity> exercises);

    @Query("DELETE FROM exercises")
    void deleteAll();
}
