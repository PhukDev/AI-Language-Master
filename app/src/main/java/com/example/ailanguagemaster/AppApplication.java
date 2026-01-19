package com.example.ailanguagemaster;

import android.app.Application;
import com.example.ailanguagemaster.util.DataInitializer;
import javax.inject.Inject;
import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public class AppApplication extends Application {
    @Inject
    DataInitializer dataInitializer;

    @Override
    public void onCreate() {
        super.onCreate();
        dataInitializer.initializeDataIfNeeded();
    }
}

