package com.example.ailanguagemaster.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ailanguagemaster.data.model.UserStats;

@Dao
public interface UserStatsDao {
    @Query("SELECT * FROM user_stats WHERE userId = :userId")
    UserStats getUserStats(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserStats(UserStats stats);

    @Update
    void updateUserStats(UserStats stats);
}
