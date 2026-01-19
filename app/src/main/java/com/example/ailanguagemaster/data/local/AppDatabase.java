package com.example.ailanguagemaster.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {ExerciseEntity.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ExerciseDao exerciseDao();
}
