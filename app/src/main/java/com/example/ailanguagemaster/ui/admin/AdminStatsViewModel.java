package com.example.ailanguagemaster.ui.admin;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.data.repository.ExerciseRepository;
import com.example.ailanguagemaster.data.repository.UserRepository;
import com.example.ailanguagemaster.data.repository.UserStatsRepository;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AdminStatsViewModel extends ViewModel {
    private static final String TAG = "AdminStatsViewModel";
    
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserStatsRepository userStatsRepository;
    private final FirebaseFirestore firestore;
    private final Executor executor = Executors.newSingleThreadExecutor();
    
    private final MutableLiveData<Stats> _stats = new MutableLiveData<>();
    public LiveData<Stats> getStats() { return _stats; }
    
    // Cached values
    private int cachedTotalUsers = 0;
    private int cachedTotalExercises = 0;
    private int cachedAvgAccuracy = 0;
    private int cachedActiveToday = 0;
    private Map<String, Integer> cachedCefrDist = new HashMap<>();
    
    // Time period filter
    private TimePeriod currentPeriod = TimePeriod.LAST_30_DAYS;
    
    public enum TimePeriod {
        LAST_30_DAYS(30),
        LAST_7_DAYS(7),
        TODAY(0);
        
        public final int days;
        TimePeriod(int days) { this.days = days; }
    }

    @Inject
    public AdminStatsViewModel(UserRepository userRepository, 
                               ExerciseRepository exerciseRepository,
                               UserStatsRepository userStatsRepository) {
        this.userRepository = userRepository;
        this.exerciseRepository = exerciseRepository;
        this.userStatsRepository = userStatsRepository;
        this.firestore = FirebaseFirestore.getInstance();
        
        // Initialize CEFR distribution
        cachedCefrDist.put("A1", 0);
        cachedCefrDist.put("A2", 0);
        cachedCefrDist.put("B1", 0);
        cachedCefrDist.put("B2", 0);
        cachedCefrDist.put("C1", 0);
        
        refresh();
    }
    
    public void setTimePeriod(TimePeriod period) {
        this.currentPeriod = period;
        refresh();
    }
    
    public void refresh() {
        userRepository.syncAllUsers();
        userStatsRepository.syncAllUserStats();
        
        loadUserCountFromFirestore();
        loadExerciseCount();
        loadAggregateStatsAndCefr();
    }
    
    private void loadUserCountFromFirestore() {
        firestore.collection("users")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                cachedTotalUsers = querySnapshot != null ? querySnapshot.size() : 0;
                Log.d(TAG, "Loaded user count: " + cachedTotalUsers);
                emitStats();
            })
            .addOnFailureListener(e -> Log.e(TAG, "Failed to load user count", e));
    }
    
    private void loadExerciseCount() {
        executor.execute(() -> {
            List<ExerciseEntity> exercises = exerciseRepository.getAllExercisesLocal();
            cachedTotalExercises = exercises != null ? exercises.size() : 0;
            Log.d(TAG, "Loaded exercise count: " + cachedTotalExercises);
            emitStats();
        });
    }
    
    private void loadAggregateStatsAndCefr() {
        executor.execute(() -> {
            List<UserStats> allStats = userStatsRepository.getAllUserStatsLocal();
            
            if (allStats == null || allStats.isEmpty()) {
                Log.d(TAG, "No user stats found");
                emitStats();
                return;
            }
            
            // Calculate time boundary based on period
            long periodStart = getPeriodStartMillis();
            long todayStart = getTodayStartMillis();
            
            // Calculate aggregate stats
            int totalAccuracy = 0;
            int totalExercisesCompleted = 0;
            int activeInPeriod = 0;
            int count = 0;
            
            // Reset CEFR distribution
            Map<String, Integer> newCefrDist = new HashMap<>();
            newCefrDist.put("A1", 0);
            newCefrDist.put("A2", 0);
            newCefrDist.put("B1", 0);
            newCefrDist.put("B2", 0);
            newCefrDist.put("C1", 0);
            
            for (UserStats stats : allStats) {
                // Filter by time period - only count stats for users active in period
                boolean isActiveInPeriod = stats.getLastActiveTimestamp() >= periodStart;
                
                if (isActiveInPeriod) {
                    // Aggregate exercises
                    totalExercisesCompleted += stats.getTotalExercises();
                    
                    // Aggregate accuracy
                    if (stats.getAccuracy() > 0) {
                        totalAccuracy += stats.getAccuracy();
                        count++;
                    }
                    
                    activeInPeriod++;
                    
                    // CEFR distribution based on accuracy (only active users)
                    int acc = stats.getAccuracy();
                    if (acc <= 20) newCefrDist.put("A1", newCefrDist.get("A1") + 1);
                    else if (acc <= 40) newCefrDist.put("A2", newCefrDist.get("A2") + 1);
                    else if (acc <= 60) newCefrDist.put("B1", newCefrDist.get("B1") + 1);
                    else if (acc <= 80) newCefrDist.put("B2", newCefrDist.get("B2") + 1);
                    else newCefrDist.put("C1", newCefrDist.get("C1") + 1);
                }
            }
            
            cachedAvgAccuracy = count > 0 ? totalAccuracy / count : 0;
            cachedActiveToday = activeInPeriod;
            cachedTotalExercises = totalExercisesCompleted;
            cachedCefrDist = newCefrDist;
            
            Log.d(TAG, "Loaded aggregate stats (period=" + currentPeriod + "): accuracy=" + cachedAvgAccuracy + 
                       ", active=" + cachedActiveToday + 
                       ", exercises=" + cachedTotalExercises);
            
            emitStats();
        });
    }
    
    private long getPeriodStartMillis() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        
        if (currentPeriod == TimePeriod.TODAY) {
            // Today only
            return cal.getTimeInMillis();
        } else {
            // Subtract days
            cal.add(java.util.Calendar.DAY_OF_YEAR, -currentPeriod.days);
            return cal.getTimeInMillis();
        }
    }
    
    private long getTodayStartMillis() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
    
    private void emitStats() {
        _stats.postValue(new Stats(
            cachedTotalUsers,
            cachedTotalExercises,
            cachedAvgAccuracy,
            cachedActiveToday,
            new HashMap<>(cachedCefrDist)
        ));
    }
    
    public static class Stats {
        public final int totalUsers;
        public final int totalExercises;
        public final int avgAccuracy;
        public final int activeToday;
        public final Map<String, Integer> cefrDistribution;
        
        public Stats(int totalUsers, int totalExercises, int avgAccuracy, int activeToday, Map<String, Integer> cefrDistribution) {
            this.totalUsers = totalUsers;
            this.totalExercises = totalExercises;
            this.avgAccuracy = avgAccuracy;
            this.activeToday = activeToday;
            this.cefrDistribution = cefrDistribution;
        }
    }
}
