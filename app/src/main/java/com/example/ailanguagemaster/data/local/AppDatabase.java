package com.example.ailanguagemaster.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.ailanguagemaster.data.model.UserStats;

@Database(entities = {ExerciseEntity.class, UserStats.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ExerciseDao exerciseDao();
    public abstract UserStatsDao userStatsDao();
}
