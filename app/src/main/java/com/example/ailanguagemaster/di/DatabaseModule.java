package com.example.ailanguagemaster.di;

import android.content.Context;

import androidx.room.Room;

import com.example.ailanguagemaster.data.local.AppDatabase;
import com.example.ailanguagemaster.data.local.ExerciseDao;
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
}
