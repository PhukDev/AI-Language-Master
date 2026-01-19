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

    public ExerciseEntity getExerciseById(String id) {
        return exerciseDao.getExerciseById(id);
    }
}
