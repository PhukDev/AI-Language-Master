package com.example.ailanguagemaster.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import java.util.List;

import com.example.ailanguagemaster.data.model.User;

/**
 * Data Access Object for User entity.
 */
@Dao
public interface UserDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(User user);
    
    @Update
    void updateUser(User user);
    
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    User getUserById(String uid);
    
    @Query("UPDATE users SET role = :role WHERE uid = :uid")
    void updateUserRole(String uid, String role);
    
    @Query("UPDATE users SET status = :status WHERE uid = :uid")
    void updateUserStatus(String uid, String status);
    
    @Query("UPDATE users SET lastLoginAt = :timestamp WHERE uid = :uid")
    void updateLastLogin(String uid, long timestamp);
    
    @Query("DELETE FROM users WHERE uid = :uid")
    void deleteUser(String uid);
    
    @Query("SELECT role FROM users WHERE uid = :uid LIMIT 1")
    String getUserRole(String uid);

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    LiveData<List<User>> getAllUsers();

    @Query("SELECT * FROM users WHERE role = 'user' ORDER BY createdAt DESC")
    LiveData<List<User>> getAllStudents();
}
