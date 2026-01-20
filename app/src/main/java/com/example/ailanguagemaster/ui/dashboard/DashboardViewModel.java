package com.example.ailanguagemaster.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.Mastery;
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.data.repository.AuthRepository;
import com.example.ailanguagemaster.data.repository.MasteryRepository;
import com.example.ailanguagemaster.data.repository.UserStatsRepository;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class DashboardViewModel extends ViewModel {
    private final MasteryRepository masteryRepository;
    private final UserStatsRepository userStatsRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<List<Mastery>> _masteryList = new MutableLiveData<>(new ArrayList<>());
    public LiveData<List<Mastery>> getMasteryList() { return _masteryList; }

    private final MutableLiveData<UserStats> _userStats = new MutableLiveData<>();
    public LiveData<UserStats> getUserStats() { return _userStats; }

    private final MutableLiveData<String> _greeting = new MutableLiveData<>();
    public LiveData<String> getGreeting() { return _greeting; }

    private final MutableLiveData<Map<String, String>> _skillLabels = new MutableLiveData<>(new HashMap<>());
    public LiveData<Map<String, String>> getSkillLabels() { return _skillLabels; }

    @Inject
    public DashboardViewModel(MasteryRepository masteryRepository, 
                            UserStatsRepository userStatsRepository,
                            AuthRepository authRepository) {
        this.masteryRepository = masteryRepository;
        this.userStatsRepository = userStatsRepository;
        this.authRepository = authRepository;
        
        updateGreeting();
        loadData();
    }

    private void updateGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 5 && hour < 12) _greeting.setValue("Chào buổi sáng,");
        else if (hour >= 12 && hour < 18) _greeting.setValue("Chào buổi chiều,");
        else _greeting.setValue("Chào buổi tối,");
    }

    private void loadData() {
        String userId = authRepository.getCurrentUser() != null ? authRepository.getCurrentUser().getUid() : "guest";
        
        // Load Mastery
        if (!userId.equals("guest")) {
            masteryRepository.getMasteryByUserId(userId)
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        List<Mastery> list = queryDocumentSnapshots.toObjects(Mastery.class);
                        _masteryList.setValue(list);
                    });
        }

        // Load Stats
        userStatsRepository.getUserStats(userId, stats -> {
            _userStats.postValue(stats);
        });
        
        // Skill Labels
        Map<String, String> labels = new HashMap<>();
        labels.put("reading", "Reading");
        labels.put("writing", "Writing");
        labels.put("grammar", "Grammar");
        labels.put("vocabulary", "Vocab");
        _skillLabels.setValue(labels);
    }
}
