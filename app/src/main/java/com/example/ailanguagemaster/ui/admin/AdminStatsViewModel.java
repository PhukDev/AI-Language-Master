package com.example.ailanguagemaster.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.repository.UserRepository;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AdminStatsViewModel extends ViewModel {
    private final UserRepository userRepository;
    private final MediatorLiveData<Stats> stats = new MediatorLiveData<>();

    @Inject
    public AdminStatsViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
        LiveData<List<User>> users = userRepository.getAllUsers(); // Get ALL users (incl. admins if needed, though usually stats are for students)
        
        stats.addSource(users, userList -> {
            if (userList == null) return;
            
            int totalUsers = userList.size();
            // Mock other stats for now based on total users or random generation until real metrics exist
            // In a real app, I'd query UserStats table.
            
            // For now, let's just make Total Users real, and placeholder the rest intelligently
            Stats current = stats.getValue();
            if (current == null) {
                stats.setValue(new Stats(totalUsers, "0%", "N/A", "0"));
            } else {
                stats.setValue(new Stats(totalUsers, current.completionRate, current.avgLevel, current.aiFeedback));
            }
        });
        
        refresh();
    }
    
    public LiveData<Stats> getStats() {
        return stats;
    }

    public void refresh() {
        userRepository.syncAllUsers();
    }
    
    public static class Stats {
        public final int totalUsers;
        public final String completionRate;
        public final String avgLevel;
        public final String aiFeedback;
        
        public Stats(int totalUsers, String completionRate, String avgLevel, String aiFeedback) {
            this.totalUsers = totalUsers;
            this.completionRate = completionRate;
            this.avgLevel = avgLevel;
            this.aiFeedback = aiFeedback;
        }
    }
}
