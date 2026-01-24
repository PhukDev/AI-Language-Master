package com.example.ailanguagemaster.util;

import android.content.Context;
import android.util.Log;

import com.example.ailanguagemaster.data.local.ExerciseDao;
import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.local.SkillTagDao;
import com.example.ailanguagemaster.data.local.SkillTagEntity;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
    private final SkillTagDao skillTagDao;
    private final ExecutorService executorService;

    @Inject
    public DataInitializer(@ApplicationContext Context context, ExerciseDao exerciseDao, SkillTagDao skillTagDao) {
        this.context = context;
        this.exerciseDao = exerciseDao;
        this.skillTagDao = skillTagDao;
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
                        
                        // Extract and seed Skill Tags
                        seedSkillTagsFromExercises(exercises, gson);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error initializing data", e);
            }
        });
    }

    private void seedSkillTagsFromExercises(List<ExerciseEntity> exercises, Gson gson) {
        Set<String> processedIds = new HashSet<>();
        List<SkillTagEntity> skillTags = new ArrayList<>();
        Type tagType = new TypeToken<List<String>>() {}.getType();

        for (ExerciseEntity exercise : exercises) {
            String tagsJson = exercise.getSkillTagIds();
            if (tagsJson == null || tagsJson.isEmpty()) continue;

            try {
                List<String> tagIds = gson.fromJson(tagsJson, tagType);
                if (tagIds != null) {
                    for (String id : tagIds) {
                        if (!processedIds.contains(id)) {
                            processedIds.add(id);
                            // Create a basic SkillTagEntity
                            String name = id.substring(0, 1).toUpperCase() + id.substring(1).replace("_", " ");
                            skillTags.add(new SkillTagEntity(
                                    id,
                                    name,
                                    exercise.getType(),
                                    0.5,
                                    "active"
                            ));
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error parsing tags for exercise: " + exercise.getId(), e);
            }
        }

        if (!skillTags.isEmpty()) {
            skillTagDao.insertSkillTags(skillTags);
            Log.d(TAG, "Successfully seeded " + skillTags.size() + " skill tags from exercises");
        }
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
