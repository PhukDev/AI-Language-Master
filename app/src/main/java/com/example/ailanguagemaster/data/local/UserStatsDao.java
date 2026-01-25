package com.example.ailanguagemaster.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ailanguagemaster.data.model.UserStats;

import java.util.List;
import androidx.lifecycle.LiveData;

@Dao
public interface UserStatsDao {
    @Query("SELECT * FROM user_stats WHERE userId = :userId")
    UserStats getUserStats(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserStats(UserStats stats);

    @Update
    void updateUserStats(UserStats stats);

    @Query("SELECT * FROM user_stats WHERE isSynced = 0")
    List<UserStats> getUnsyncedStats();
    
    @Query("SELECT * FROM user_stats")
    List<UserStats> getAllUserStats();
}
