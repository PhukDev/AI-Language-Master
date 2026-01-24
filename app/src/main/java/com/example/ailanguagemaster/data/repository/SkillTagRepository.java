package com.example.ailanguagemaster.data.repository;

import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.ailanguagemaster.data.local.SkillTagDao;
import com.example.ailanguagemaster.data.local.SkillTagEntity;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class SkillTagRepository {
    private static final String TAG = "SkillTagRepository";
    private static final String COLLECTION_SKILL_TAGS = "skill_tags";

    private final SkillTagDao skillTagDao;
    private final FirebaseFirestore firestore;
    private final Executor executor;

    @Inject
    public SkillTagRepository(SkillTagDao skillTagDao, FirebaseFirestore firestore, Executor executor) {
        this.skillTagDao = skillTagDao;
        this.firestore = firestore;
        this.executor = executor;
    }

    public LiveData<List<SkillTagEntity>> getAllSkillTags() {
        return skillTagDao.getAllSkillTags();
    }

    public LiveData<List<SkillTagEntity>> getSkillTagsByType(String type) {
        return skillTagDao.getSkillTagsByType(type);
    }

    public void syncSkillTags() {
        firestore.collection(COLLECTION_SKILL_TAGS).get()
            .addOnSuccessListener(querySnapshot -> {
                if (!querySnapshot.isEmpty()) {
                    executor.execute(() -> {
                        List<SkillTagEntity> entities = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            try {
                                SkillTagEntity entity = doc.toObject(SkillTagEntity.class);
                                if (entity != null) {
                                    entities.add(entity);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing skill tag: " + doc.getId(), e);
                            }
                        }
                        skillTagDao.insertSkillTags(entities);
                    });
                }
            })
            .addOnFailureListener(e -> Log.e(TAG, "Failed to sync skill tags", e));
    }

    public Task<Void> addSkillTag(SkillTagEntity skillTag) {
        return firestore.collection(COLLECTION_SKILL_TAGS).document(skillTag.getId())
            .set(skillTag.toMap())
            .addOnSuccessListener(aVoid -> executor.execute(() -> skillTagDao.insertSkillTag(skillTag)));
    }

    public Task<Void> updateSkillTag(SkillTagEntity skillTag) {
        return firestore.collection(COLLECTION_SKILL_TAGS).document(skillTag.getId())
            .update(skillTag.toMap())
            .addOnSuccessListener(aVoid -> executor.execute(() -> skillTagDao.updateSkillTag(skillTag)));
    }

    public Task<Void> deleteSkillTag(SkillTagEntity skillTag) {
        return firestore.collection(COLLECTION_SKILL_TAGS).document(skillTag.getId())
            .delete()
            .addOnSuccessListener(aVoid -> executor.execute(() -> skillTagDao.deleteSkillTag(skillTag)));
    }
}
