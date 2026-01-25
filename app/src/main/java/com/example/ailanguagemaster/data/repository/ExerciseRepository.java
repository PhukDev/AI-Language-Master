package com.example.ailanguagemaster.data.repository;

import com.example.ailanguagemaster.data.local.ExerciseDao;
import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.model.Exercise;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class ExerciseRepository {
    private final FirebaseFirestore firestore;
    private final ExerciseDao exerciseDao;

    @Inject
    public ExerciseRepository(FirebaseFirestore firestore, ExerciseDao exerciseDao) {
        this.firestore = firestore;
        this.exerciseDao = exerciseDao;
    }

    public Task<QuerySnapshot> getExercisesByTypeRemote(Exercise.Type type) {
        return firestore.collection("exercises")
                .whereEqualTo("type", type.name())
                .get();
    }

    public List<ExerciseEntity> getExercisesByTypeLocal(String type) {
        return exerciseDao.getExercisesByType(type);
    }

    public androidx.lifecycle.LiveData<List<ExerciseEntity>> getAllExercises() {
        return exerciseDao.getAllExercises();
    }
    
    public List<ExerciseEntity> getAllExercisesLocal() {
        return exerciseDao.getAllExercisesSync();
    }

    public void syncAllExercises() {
        firestore.collection("exercises").get()
            .addOnSuccessListener(querySnapshot -> {
                if (!querySnapshot.isEmpty()) {
                    List<ExerciseEntity> exercises = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String id = doc.getId();
                        String title = doc.getString("title");
                        String content = doc.getString("content");
                        String type = doc.getString("type");
                        String skillTagIds = doc.getString("skillTagIds");
                        String questionsJson = doc.getString("questionsJson");
                        
                        exercises.add(new ExerciseEntity(id, title, content, type, skillTagIds, questionsJson));
                    }
                    new Thread(() -> exerciseDao.insertExercises(exercises)).start();
                }
            });
    }

    public ExerciseEntity getExerciseById(String id) {
        return exerciseDao.getExerciseById(id);
    }

    public Task<Void> addExercise(ExerciseEntity exercise) {
        return firestore.collection("exercises").document(exercise.getId())
                .set(exercise.toMap())
                .addOnSuccessListener(aVoid -> {
                    new Thread(() -> exerciseDao.insertExercise(exercise)).start();
                });
    }

    public Task<Void> updateExercise(ExerciseEntity exercise) {
        return firestore.collection("exercises").document(exercise.getId())
                .set(exercise.toMap())
                .addOnSuccessListener(aVoid -> {
                    new Thread(() -> exerciseDao.updateExercise(exercise)).start();
                });
    }

    public Task<Void> deleteExercise(ExerciseEntity exercise) {
        return firestore.collection("exercises").document(exercise.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    new Thread(() -> exerciseDao.deleteExercise(exercise)).start();
                });
    }
}
