package com.example.ailanguagemaster.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.model.UserStats;

@Database(entities = {ExerciseEntity.class, UserStats.class, User.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ExerciseDao exerciseDao();
    public abstract UserStatsDao userStatsDao();
    public abstract UserDao userDao();
}
