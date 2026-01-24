package com.example.ailanguagemaster.di;

import android.content.Context;
import com.example.ailanguagemaster.AppApplication;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Named;
import javax.inject.Singleton;

@Module
@InstallIn(SingletonComponent.class)
public class AppModule {

    @Provides
    @Singleton
    public AppApplication provideApplication(@ApplicationContext Context app) {
        return (AppApplication) app;
    }

    @Provides
    @Named("gemini_api_key")
    @Singleton
    public String provideGeminiApiKey() {
        return com.example.ailanguagemaster.BuildConfig.GEMINI_API_KEY;
    }

    @Provides
    @Singleton
    public Executor provideExecutor() {
        return Executors.newSingleThreadExecutor();
    }
}
