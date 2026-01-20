package com.example.ailanguagemaster.data.repository;

import com.example.ailanguagemaster.data.local.UserStatsDao;
import com.example.ailanguagemaster.data.model.UserStats;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class UserStatsRepository {
    private final UserStatsDao userStatsDao;
    private final FirebaseFirestore firestore;
    private final Executor executor = Executors.newSingleThreadExecutor();

    @Inject
    public UserStatsRepository(UserStatsDao userStatsDao, FirebaseFirestore firestore) {
        this.userStatsDao = userStatsDao;
        this.firestore = firestore;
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
            userStatsDao.updateUserStats(stats);
            if (!stats.getUserId().equals("guest")) {
                firestore.collection("stats").document(stats.getUserId()).set(stats);
            }
        });
    }

    public interface UserStatsCallback {
        void onSuccess(UserStats stats);
    }
}
