package com.example.ailanguagemaster.util;

import android.content.Context;
import android.util.Log;

import com.example.ailanguagemaster.data.local.ExerciseDao;
import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class DataInitializer {
    private static final String TAG = "DataInitializer";
    private final Context context;
    private final ExerciseDao exerciseDao;
    private final ExecutorService executorService;

    @Inject
    public DataInitializer(@ApplicationContext Context context, ExerciseDao exerciseDao) {
        this.context = context;
        this.exerciseDao = exerciseDao;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public void initializeDataIfNeeded() {
        executorService.execute(() -> {
            try {
                String json = loadJSONFromAsset("data/exercises.json");
                if (json != null) {
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<ExerciseEntity>>() {}.getType();
                    List<ExerciseEntity> exercises = gson.fromJson(json, listType);

                    if (exercises != null && !exercises.isEmpty()) {
                        exerciseDao.insertExercises(exercises);
                        Log.d(TAG, "Successfully initialized " + exercises.size() + " exercises");
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error initializing data", e);
            }
        });
    }

    private String loadJSONFromAsset(String fileName) {
        String json = null;
        try {
            InputStream is = context.getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            Log.e(TAG, "Error reading asset file: " + fileName, ex);
            return null;
        }
        return json;
    }
}
