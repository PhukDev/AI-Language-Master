package com.example.ailanguagemaster.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.Mastery;
import com.example.ailanguagemaster.data.repository.MasteryRepository;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class DashboardViewModel extends ViewModel {
    private final MasteryRepository masteryRepository;
    private final FirebaseAuth firebaseAuth;

    private final MutableLiveData<List<Mastery>> _masteryList = new MutableLiveData<>(new ArrayList<>());
    public LiveData<List<Mastery>> getMasteryList() { return _masteryList; }

    private final MutableLiveData<Map<String, String>> _skillLabels = new MutableLiveData<>(new HashMap<>());
    public LiveData<Map<String, String>> getSkillLabels() { return _skillLabels; }

    @Inject
    public DashboardViewModel(MasteryRepository masteryRepository, FirebaseAuth firebaseAuth) {
        this.masteryRepository = masteryRepository;
        this.firebaseAuth = firebaseAuth;
        loadMasteryData();
    }

    private void loadMasteryData() {
        String userId = firebaseAuth.getUid();
        if (userId == null) return;

        masteryRepository.getMasteryByUserId(userId)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Mastery> list = queryDocumentSnapshots.toObjects(Mastery.class);
                    _masteryList.setValue(list);
                });
        
        // Mock labels for now
        Map<String, String> labels = new HashMap<>();
        labels.put("WR_GRAMMAR", "Grammar");
        labels.put("WR_VOCAB", "Vocabulary");
        labels.put("RD_COMP", "Reading Comp");
        labels.put("RD_SPEED", "Reading Speed");
        labels.put("WR_COHESION", "Cohesion");
        _skillLabels.setValue(labels);
    }
}
