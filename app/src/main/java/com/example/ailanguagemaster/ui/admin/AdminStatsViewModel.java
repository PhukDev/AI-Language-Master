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
    
    // Cached values - these are TOTALS in the system
    private int cachedTotalUsers = 0;
    private int cachedTotalExercisesInSystem = 0;
    
    // Cached values - filtered by period
    private int cachedExercisesCompletedInPeriod = 0;
    private int cachedAvgAccuracy = 0;
    private int cachedActiveInPeriod = 0;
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
        // Only reload aggregate stats when period changes (users and exercises in system don't change)
        loadAggregateStatsAndCefr();
    }
    
    public void refresh() {
        userRepository.syncAllUsers();
        userStatsRepository.syncAllUserStats();
        
        loadUserCountFromFirestore();
        loadExerciseCountInSystem();
        loadAggregateStatsAndCefr();
    }
    
    private void loadUserCountFromFirestore() {
        firestore.collection("users")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                cachedTotalUsers = querySnapshot != null ? querySnapshot.size() : 0;
                Log.d(TAG, "Loaded total user count: " + cachedTotalUsers);
                emitStats();
            })
            .addOnFailureListener(e -> Log.e(TAG, "Failed to load user count", e));
    }
    
    private void loadExerciseCountInSystem() {
        executor.execute(() -> {
            List<ExerciseEntity> exercises = exerciseRepository.getAllExercisesLocal();
            cachedTotalExercisesInSystem = exercises != null ? exercises.size() : 0;
            Log.d(TAG, "Loaded exercise count in system: " + cachedTotalExercisesInSystem);
            emitStats();
        });
    }
    
    private void loadAggregateStatsAndCefr() {
        executor.execute(() -> {
            List<UserStats> allStats = userStatsRepository.getAllUserStatsLocal();
            
            if (allStats == null || allStats.isEmpty()) {
                Log.d(TAG, "No user stats found");
                cachedExercisesCompletedInPeriod = 0;
                cachedAvgAccuracy = 0;
                cachedActiveInPeriod = 0;
                cachedCefrDist = new HashMap<>();
                cachedCefrDist.put("A1", 0);
                cachedCefrDist.put("A2", 0);
                cachedCefrDist.put("B1", 0);
                cachedCefrDist.put("B2", 0);
                cachedCefrDist.put("C1", 0);
                emitStats();
                return;
            }
            
            // Calculate time boundary based on period
            long periodStart = getPeriodStartMillis();
            
            // Calculate aggregate stats
            int totalAccuracy = 0;
            int totalExercisesCompleted = 0;
            int activeInPeriod = 0;
            int userCountWithAccuracy = 0;
            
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
                    // Count active users
                    activeInPeriod++;
                    
                    // Aggregate exercises completed based on period
                    // For TODAY: use completedToday (accurate daily count)
                    // For other periods: use totalExercises (cumulative, not accurate per-period)
                    if (currentPeriod == TimePeriod.TODAY) {
                        totalExercisesCompleted += stats.getCompletedToday();
                    } else {
                        totalExercisesCompleted += stats.getTotalExercises();
                    }
                    
                    // Aggregate accuracy (only count users with accuracy > 0)
                    if (stats.getAccuracy() > 0) {
                        totalAccuracy += stats.getAccuracy();
                        userCountWithAccuracy++;
                    }
                    
                    // CEFR distribution based on accuracy (only active users)
                    int acc = stats.getAccuracy();
                    if (acc <= 20) newCefrDist.put("A1", newCefrDist.get("A1") + 1);
                    else if (acc <= 40) newCefrDist.put("A2", newCefrDist.get("A2") + 1);
                    else if (acc <= 60) newCefrDist.put("B1", newCefrDist.get("B1") + 1);
                    else if (acc <= 80) newCefrDist.put("B2", newCefrDist.get("B2") + 1);
                    else newCefrDist.put("C1", newCefrDist.get("C1") + 1);
                }
            }
            
            cachedAvgAccuracy = userCountWithAccuracy > 0 ? totalAccuracy / userCountWithAccuracy : 0;
            cachedActiveInPeriod = activeInPeriod;
            cachedExercisesCompletedInPeriod = totalExercisesCompleted;
            cachedCefrDist = newCefrDist;
            
            Log.d(TAG, "Loaded aggregate stats (period=" + currentPeriod + "): " +
                       "active=" + cachedActiveInPeriod + 
                       ", exercises=" + cachedExercisesCompletedInPeriod +
                       ", accuracy=" + cachedAvgAccuracy + "%");
            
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
            // Today only - from midnight today
            return cal.getTimeInMillis();
        } else {
            // Subtract days
            cal.add(java.util.Calendar.DAY_OF_YEAR, -currentPeriod.days);
            return cal.getTimeInMillis();
        }
    }
    
    private void emitStats() {
        // For display:
        // - totalUsers: show active in period for filtered views, total for 30 days
        // - totalExercises: show exercises completed in period
        // - avgAccuracy: from filtered users
        // - activeToday: active in period
        
        int displayUsers = (currentPeriod == TimePeriod.LAST_30_DAYS) 
            ? cachedTotalUsers 
            : cachedActiveInPeriod;
        
        _stats.postValue(new Stats(
            displayUsers,
            cachedExercisesCompletedInPeriod,
            cachedAvgAccuracy,
            cachedActiveInPeriod,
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
