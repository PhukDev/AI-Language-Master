package com.example.ailanguagemaster.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.repository.UserRepository;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AdminStudentsViewModel extends ViewModel {
    private final UserRepository userRepository;
    private final LiveData<List<User>> students;

    private final androidx.lifecycle.MediatorLiveData<Stats> stats = new androidx.lifecycle.MediatorLiveData<>();

    @Inject
    public AdminStudentsViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.students = userRepository.getAllStudents();
        
        // Calculate stats whenever students list updates
        stats.addSource(students, userList -> {
            if (userList == null) return;
            
            int total = userList.size();
            int active = 0;
            int inactive = 0;
            long thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000);
            
            for (User user : userList) {
                if (user.getLastLoginAt() > thirtyDaysAgo) {
                    active++;
                } else {
                    inactive++;
                }
            }
            stats.setValue(new Stats(total, active, inactive));
        });
        
        refresh();
    }

    public LiveData<List<User>> getStudents() {
        return students;
    }
    
    public LiveData<Stats> getStats() {
        return stats;
    }

    public void refresh() {
        userRepository.syncAllUsers();
    }
    
    public static class Stats {
        public final int total;
        public final int active;
        public final int inactive;
        
        public Stats(int total, int active, int inactive) {
            this.total = total;
            this.active = active;
            this.inactive = inactive;
        }
    }
}
