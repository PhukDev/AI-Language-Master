package com.example.ailanguagemaster.data.repository;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.example.ailanguagemaster.data.local.UserStatsDao;
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.data.sync.SyncWorker;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class UserStatsRepository {
    private final UserStatsDao userStatsDao;
    private final FirebaseFirestore firestore;
    private final Context context;
    private final Executor executor = Executors.newSingleThreadExecutor();

    @Inject
    public UserStatsRepository(UserStatsDao userStatsDao, FirebaseFirestore firestore, @ApplicationContext Context context) {
        this.userStatsDao = userStatsDao;
        this.firestore = firestore;
        this.context = context;
    }

    public void getUserStats(final String userId, final UserStatsCallback callback) {
        executor.execute(() -> {
            final UserStats localStats = userStatsDao.getUserStats(userId);
            
            if (userId.equals("guest")) {
                UserStats guestStats = localStats;
                if (guestStats == null) {
                    guestStats = new UserStats("guest");
                    userStatsDao.insertUserStats(guestStats);
                }
                callback.onSuccess(guestStats);
            } else {
                // For logged-in users, try to fetch from Firestore
                firestore.collection("stats").document(userId).get()
                        .addOnSuccessListener(documentSnapshot -> {
                            UserStats remoteStats = documentSnapshot.toObject(UserStats.class);
                            if (remoteStats != null) {
                                // Sync to local
                                remoteStats.setSynced(true);
                                executor.execute(() -> userStatsDao.insertUserStats(remoteStats));
                                callback.onSuccess(remoteStats);
                            } else {
                                // Fallback to local or create new
                                callback.onSuccess(localStats != null ? localStats : new UserStats(userId));
                            }
                        })
                        .addOnFailureListener(e -> {
                            // Offline fallback
                            callback.onSuccess(localStats != null ? localStats : new UserStats(userId));
                        });
            }
        });
    }

    public void updateStats(UserStats stats) {
        executor.execute(() -> {
            // Mark as needing sync and update timestamp
            stats.setSynced(false);
            stats.setLastUpdated(System.currentTimeMillis());
            
            // Use insertUserStats which has REPLACE strategy (works for both insert and update)
            userStatsDao.insertUserStats(stats);

            // Sync to Firestore directly for immediate visibility
            if (!stats.getUserId().equals("guest")) {
                firestore.collection("stats")
                    .document(stats.getUserId())
                    .set(stats)
                    .addOnSuccessListener(aVoid -> {
                        // Mark as synced after successful upload
                        stats.setSynced(true);
                        executor.execute(() -> userStatsDao.insertUserStats(stats));
                        android.util.Log.d("UserStatsRepository", "Stats synced to Firestore: " + stats.getTotalExercises() + " exercises");
                    })
                    .addOnFailureListener(e -> {
                        // Schedule sync for later if direct sync fails
                        android.util.Log.e("UserStatsRepository", "Direct sync failed, scheduling worker", e);
                        enqueueSyncWorker();
                    });
            }
        });
    }

    private void enqueueSyncWorker() {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest syncRequest = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(context).enqueue(syncRequest);
    }
    
    /**
     * Get aggregate statistics across all users.
     */
    public void getAggregateStats(AggregateStatsCallback callback) {
        executor.execute(() -> {
            java.util.List<UserStats> allStats = userStatsDao.getAllUserStats();
            int totalAccuracy = 0;
            int activeToday = 0;
            int totalExercises = 0;
            int count = 0;
            
            long todayStart = getTodayStartMillis();
            
            for (UserStats stats : allStats) {
                totalExercises += stats.getTotalExercises();
                if (stats.getAccuracy() > 0) {
                    totalAccuracy += stats.getAccuracy();
                    count++;
                }
                if (stats.getLastActiveTimestamp() >= todayStart) {
                    activeToday++;
                }
            }
            
            int avgAccuracy = count > 0 ? totalAccuracy / count : 0;
            callback.onResult(new AggregateStats(avgAccuracy, activeToday, totalExercises));
        });
    }

    /**
     * Sync all users stats from Firestore (Admin only).
     */
    public void syncAllUserStats() {
        firestore.collection("stats").get()
            .addOnSuccessListener(querySnapshot -> {
                if (!querySnapshot.isEmpty()) {
                    executor.execute(() -> {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            try {
                                UserStats stats = doc.toObject(UserStats.class);
                                if (stats != null) {
                                    stats.setSynced(true);
                                    userStatsDao.insertUserStats(stats);
                                }
                            } catch (Exception e) {
                                android.util.Log.e("UserStatsRepository", "Error syncing stats: " + doc.getId(), e);
                            }
                        }
                    });
                }
            })
            .addOnFailureListener(e -> android.util.Log.e("UserStatsRepository", "Failed to sync all stats", e));
    }
    
    private long getTodayStartMillis() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    public interface UserStatsCallback {
        void onSuccess(UserStats stats);
    }
    
    public interface AggregateStatsCallback {
        void onResult(AggregateStats stats);
    }
    
    public java.util.List<UserStats> getAllUserStatsLocal() {
        return userStatsDao.getAllUserStats();
    }

    public static class AggregateStats {
        public final int avgAccuracy;
        public final int activeToday;
        public final int totalExercises;
        
        public AggregateStats(int avgAccuracy, int activeToday, int totalExercises) {
            this.avgAccuracy = avgAccuracy;
            this.activeToday = activeToday;
            this.totalExercises = totalExercises;
        }
    }
}

