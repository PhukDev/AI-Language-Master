package com.example.ailanguagemaster.di;

import android.content.Context;

import androidx.room.Room;

import com.example.ailanguagemaster.data.local.AppDatabase;
import com.example.ailanguagemaster.data.local.ExerciseDao;
import com.example.ailanguagemaster.data.local.SkillTagDao;
import com.example.ailanguagemaster.data.local.UserDao;
import com.example.ailanguagemaster.data.local.UserStatsDao;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class DatabaseModule {

    @Provides
    @Singleton
    public AppDatabase provideDatabase(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, "ailanguagemaster.db")
                .addMigrations(AppDatabase.MIGRATION_3_4, AppDatabase.MIGRATION_4_5, AppDatabase.MIGRATION_5_6)
                .fallbackToDestructiveMigration()
                .build();
    }

    @Provides
    @Singleton
    public ExerciseDao provideExerciseDao(AppDatabase database) {
        return database.exerciseDao();
    }

    @Provides
    @Singleton
    public UserStatsDao provideUserStatsDao(AppDatabase database) {
        return database.userStatsDao();
    }

    @Provides
    @Singleton
    public UserDao provideUserDao(AppDatabase database) {
        return database.userDao();
    }

    @Provides
    @Singleton
    public SkillTagDao provideSkillTagDao(AppDatabase database) {
        return database.skillTagDao();
    }
}
