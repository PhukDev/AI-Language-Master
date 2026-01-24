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
            userStatsDao.updateUserStats(stats);

            // Schedule sync for when network is available
            if (!stats.getUserId().equals("guest")) {
                enqueueSyncWorker();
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

    public interface UserStatsCallback {
        void onSuccess(UserStats stats);
    }
}
