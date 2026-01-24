package com.example.ailanguagemaster.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.repository.UserRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AdminStudentsViewModel extends ViewModel {
    
    public enum FilterType { ALL, ACTIVE, INACTIVE, LOCKED }
    public enum SortType { NAME_ASC, NAME_DESC, NEWEST, OLDEST }
    
    private final UserRepository userRepository;
    private final LiveData<List<User>> allStudents;
    private final MediatorLiveData<List<User>> filteredStudents = new MediatorLiveData<>();
    private final MediatorLiveData<Stats> stats = new MediatorLiveData<>();
    
    private final MutableLiveData<FilterType> currentFilter = new MutableLiveData<>(FilterType.ALL);
    private final MutableLiveData<SortType> currentSort = new MutableLiveData<>(SortType.NEWEST);

    @Inject
    public AdminStudentsViewModel(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.allStudents = userRepository.getAllStudents();
        
        // Setup filtered students mediator
        filteredStudents.addSource(allStudents, users -> applyFilterAndSort());
        filteredStudents.addSource(currentFilter, filter -> applyFilterAndSort());
        filteredStudents.addSource(currentSort, sort -> applyFilterAndSort());
        
        // Calculate stats whenever students list updates
        stats.addSource(allStudents, userList -> {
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
    
    private void applyFilterAndSort() {
        List<User> users = allStudents.getValue();
        if (users == null) {
            filteredStudents.setValue(new ArrayList<>());
            return;
        }
        
        FilterType filter = currentFilter.getValue();
        SortType sort = currentSort.getValue();
        if (filter == null) filter = FilterType.ALL;
        if (sort == null) sort = SortType.NEWEST;
        
        long thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000);
        
        // Filter
        List<User> filtered = new ArrayList<>();
        for (User user : users) {
            switch (filter) {
                case ALL:
                    filtered.add(user);
                    break;
                case ACTIVE:
                    if (user.getLastLoginAt() > thirtyDaysAgo && !user.isLocked()) {
                        filtered.add(user);
                    }
                    break;
                case INACTIVE:
                    if (user.getLastLoginAt() <= thirtyDaysAgo && !user.isLocked()) {
                        filtered.add(user);
                    }
                    break;
                case LOCKED:
                    if (user.isLocked()) {
                        filtered.add(user);
                    }
                    break;
            }
        }
        
        // Sort
        final SortType finalSort = sort;
        Collections.sort(filtered, (u1, u2) -> {
            switch (finalSort) {
                case NAME_ASC:
                    String n1 = u1.getDisplayName() != null ? u1.getDisplayName() : "";
                    String n2 = u2.getDisplayName() != null ? u2.getDisplayName() : "";
                    return n1.compareToIgnoreCase(n2);
                case NAME_DESC:
                    String nd1 = u1.getDisplayName() != null ? u1.getDisplayName() : "";
                    String nd2 = u2.getDisplayName() != null ? u2.getDisplayName() : "";
                    return nd2.compareToIgnoreCase(nd1);
                case NEWEST:
                    return Long.compare(u2.getCreatedAt(), u1.getCreatedAt());
                case OLDEST:
                    return Long.compare(u1.getCreatedAt(), u2.getCreatedAt());
                default:
                    return 0;
            }
        });
        
        filteredStudents.setValue(filtered);
    }
    
    public void setFilter(FilterType filter) {
        currentFilter.setValue(filter);
    }
    
    public void setSort(SortType sort) {
        currentSort.setValue(sort);
    }
    
    public LiveData<List<User>> getStudents() {
        return filteredStudents;
    }
    
    public LiveData<Stats> getStats() {
        return stats;
    }

    public void refresh() {
        userRepository.syncAllUsers();
    }

    public void lockUser(String uid) {
        userRepository.lockUser(uid);
    }

    public void unlockUser(String uid) {
        userRepository.unlockUser(uid);
    }

    /**
     * Update student information (display name, role, status).
     */
    public void updateStudent(String uid, String displayName, String role, String status) {
        userRepository.updateDisplayName(uid, displayName);
        userRepository.updateUserRole(uid, role);
        
        if ("locked".equalsIgnoreCase(status)) {
            userRepository.lockUser(uid);
        } else {
            userRepository.unlockUser(uid);
        }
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
