package com.example.ailanguagemaster.ui.dashboard;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.Mastery;
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.data.repository.AuthRepository;
import com.example.ailanguagemaster.data.repository.MasteryRepository;
import com.example.ailanguagemaster.data.repository.UserStatsRepository;
import com.example.ailanguagemaster.util.ProfileImageHelper;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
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
    private final ProfileImageHelper profileImageHelper;
    private final FirebaseFirestore firestore;
    private final Executor executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<Mastery>> _masteryList = new MutableLiveData<>(new ArrayList<>());
    public LiveData<List<Mastery>> getMasteryList() { return _masteryList; }

    private final MutableLiveData<UserStats> _userStats = new MutableLiveData<>();
    public LiveData<UserStats> getUserStats() { return _userStats; }

    private final MutableLiveData<String> _greeting = new MutableLiveData<>();
    public LiveData<String> getGreeting() { return _greeting; }

    private final MutableLiveData<Map<String, String>> _skillLabels = new MutableLiveData<>(new HashMap<>());
    public LiveData<Map<String, String>> getSkillLabels() { return _skillLabels; }
    
    private final MutableLiveData<List<Recommendation>> _recommendations = new MutableLiveData<>(new ArrayList<>());
    public LiveData<List<Recommendation>> getRecommendations() { return _recommendations; }
    
    private final MutableLiveData<String> _profileImagePath = new MutableLiveData<>();
    public LiveData<String> getProfileImagePath() { return _profileImagePath; }

    @Inject
    public DashboardViewModel(MasteryRepository masteryRepository, 
                            UserStatsRepository userStatsRepository,
                            AuthRepository authRepository,
                            ProfileImageHelper profileImageHelper) {
        this.masteryRepository = masteryRepository;
        this.userStatsRepository = userStatsRepository;
        this.authRepository = authRepository;
        this.profileImageHelper = profileImageHelper;
        this.firestore = FirebaseFirestore.getInstance();
        
        updateGreeting();
        loadData();
        loadProfileImage();
    }

    private void loadProfileImage() {
        if (authRepository.getCurrentUser() == null) return;
        
        String userId = authRepository.getCurrentUser().getUid();
        
        // Try local first
        File localImage = profileImageHelper.getProfileImageFile(userId);
        if (localImage != null) {
            _profileImagePath.setValue(localImage.getAbsolutePath());
            return;
        }
        
        // Fallback to Firestore
        firestore.collection("users").document(userId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists() && doc.contains("profileImageBase64")) {
                    String base64 = doc.getString("profileImageBase64");
                    if (base64 != null && !base64.isEmpty()) {
                        executor.execute(() -> {
                            String path = profileImageHelper.base64ToImage(base64, userId);
                            if (path != null) {
                                _profileImagePath.postValue(path);
                            }
                        });
                    }
                }
            });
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
                        generateRecommendations(list);
                    });
        } else {
            // Guest mode - show default recommendations
            generateDefaultRecommendations();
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
    
    private void generateRecommendations(List<Mastery> masteryList) {
        List<Recommendation> recommendations = new ArrayList<>();
        
        if (masteryList == null || masteryList.isEmpty()) {
            generateDefaultRecommendations();
            return;
        }
        
        // Sort by probability (ascending) to find weakest skills
        List<Mastery> sorted = new ArrayList<>(masteryList);
        Collections.sort(sorted, Comparator.comparingDouble(Mastery::getProbability));
        
        // Generate recommendations for top 2 weakest skills
        int count = Math.min(2, sorted.size());
        for (int i = 0; i < count; i++) {
            Mastery m = sorted.get(i);
            String skillId = m.getSkillTagId().toLowerCase();
            int percent = (int) (m.getProbability() * 100);
            
            if (skillId.contains("reading")) {
                recommendations.add(new Recommendation(
                    "READING",
                    "Cải thiện kỹ năng đọc hiểu",
                    "Mastery: " + percent + "% - Cần luyện tập thêm",
                    "reading"
                ));
            } else if (skillId.contains("writing")) {
                recommendations.add(new Recommendation(
                    "WRITING", 
                    "Nâng cao kỹ năng viết",
                    "Mastery: " + percent + "% - Cần luyện tập thêm",
                    "writing"
                ));
            } else if (skillId.contains("grammar")) {
                recommendations.add(new Recommendation(
                    "GRAMMAR",
                    "Củng cố ngữ pháp",
                    "Mastery: " + percent + "% - Cần ôn tập",
                    "reading"
                ));
            } else if (skillId.contains("vocab")) {
                recommendations.add(new Recommendation(
                    "VOCABULARY",
                    "Mở rộng vốn từ vựng",
                    "Mastery: " + percent + "% - Cần học thêm",
                    "reading"
                ));
            }
        }
        
        if (recommendations.isEmpty()) {
            generateDefaultRecommendations();
        } else {
            _recommendations.setValue(recommendations);
        }
    }
    
    private void generateDefaultRecommendations() {
        List<Recommendation> defaults = new ArrayList<>();
        defaults.add(new Recommendation("READING", "Luyện tập Reading cơ bản", "Bắt đầu với bài đọc dễ", "reading"));
        defaults.add(new Recommendation("WRITING", "Thử sức với Writing", "Viết đoạn văn ngắn", "writing"));
        _recommendations.setValue(defaults);
    }
    
    // Recommendation data class
    public static class Recommendation {
        public final String type;
        public final String title;
        public final String description;
        public final String action; // "reading" or "writing"
        
        public Recommendation(String type, String title, String description, String action) {
            this.type = type;
            this.title = title;
            this.description = description;
            this.action = action;
        }
    }
}

