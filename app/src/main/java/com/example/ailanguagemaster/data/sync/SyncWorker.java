package com.example.ailanguagemaster.data.sync;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.hilt.work.HiltWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.ailanguagemaster.data.local.UserStatsDao;
import com.example.ailanguagemaster.data.model.UserStats;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import dagger.assisted.Assisted;
import dagger.assisted.AssistedInject;

@HiltWorker
public class SyncWorker extends Worker {

    private final UserStatsDao userStatsDao;
    private final FirebaseFirestore firestore;

    @AssistedInject
    public SyncWorker(
            @Assisted @NonNull Context context,
            @Assisted @NonNull WorkerParameters workerParams,
            UserStatsDao userStatsDao,
            FirebaseFirestore firestore) {
        super(context, workerParams);
        this.userStatsDao = userStatsDao;
        this.firestore = firestore;
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            List<UserStats> unsyncedStats = userStatsDao.getUnsyncedStats();

            for (UserStats stats : unsyncedStats) {
                // Skip guest users, they don't sync to Firestore
                if (stats.getUserId().equals("guest")) {
                    stats.setSynced(true);
                    userStatsDao.updateUserStats(stats);
                    continue;
                }

                // Sync to Firestore
                Tasks.await(firestore.collection("stats")
                        .document(stats.getUserId())
                        .set(stats));

                // Mark as synced in local DB
                stats.setSynced(true);
                userStatsDao.updateUserStats(stats);
            }

            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }
    }
}
