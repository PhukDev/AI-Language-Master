package com.example.ailanguagemaster.data.repository;

import com.example.ailanguagemaster.data.model.Mastery;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class MasteryRepository {
    private final FirebaseFirestore firestore;

    @Inject
    public MasteryRepository(FirebaseFirestore firestore) {
        this.firestore = firestore;
    }

    public Task<QuerySnapshot> getMasteryByUserId(String userId) {
        return firestore.collection("mastery")
                .whereEqualTo("userId", userId)
                .get();
    }

    public Task<Void> updateMastery(Mastery mastery) {
        String docId = mastery.getUserId() + "_" + mastery.getSkillTagId();
        return firestore.collection("mastery")
                .document(docId)
                .set(mastery, SetOptions.merge());
    }
}
