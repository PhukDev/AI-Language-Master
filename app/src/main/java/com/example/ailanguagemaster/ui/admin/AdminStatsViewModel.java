package com.example.ailanguagemaster.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.repository.ExerciseRepository;
import com.example.ailanguagemaster.data.repository.UserRepository;
import com.example.ailanguagemaster.data.repository.UserStatsRepository;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AdminStatsViewModel extends ViewModel {
    private final UserRepository userRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserStatsRepository userStatsRepository;
    private final Executor executor = Executors.newSingleThreadExecutor();
    
    private final MutableLiveData<Stats> _stats = new MutableLiveData<>();
    public LiveData<Stats> getStats() { return _stats; }
    
    private final MediatorLiveData<Integer> _totalUsers = new MediatorLiveData<>();
    private final MutableLiveData<Integer> _totalExercises = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> _avgAccuracy = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> _activeToday = new MutableLiveData<>(0);

    @Inject
    public AdminStatsViewModel(UserRepository userRepository, 
                               ExerciseRepository exerciseRepository,
                               UserStatsRepository userStatsRepository) {
        this.userRepository = userRepository;
        this.exerciseRepository = exerciseRepository;
        this.userStatsRepository = userStatsRepository;
        
        // Observe users list
        LiveData<List<User>> users = userRepository.getAllStudents();
        _totalUsers.addSource(users, userList -> {
            int count = userList != null ? userList.size() : 0;
            _totalUsers.setValue(count);
            updateStats();
        });
        
        refresh();
    }
    
    public void refresh() {
        userRepository.syncAllUsers();
        loadExerciseCount();
        loadAggregateStats();
    }
    
    private void loadExerciseCount() {
        executor.execute(() -> {
            List<ExerciseEntity> exercises = exerciseRepository.getAllExercisesLocal();
            int count = exercises != null ? exercises.size() : 0;
            _totalExercises.postValue(count);
            updateStats();
        });
    }
    
    private void loadAggregateStats() {
        userStatsRepository.getAggregateStats(aggregateStats -> {
            _avgAccuracy.postValue(aggregateStats.avgAccuracy);
            _activeToday.postValue(aggregateStats.activeToday);
            updateStats();
        });
    }
    
    private void updateStats() {
        Integer users = _totalUsers.getValue();
        Integer exercises = _totalExercises.getValue();
        Integer accuracy = _avgAccuracy.getValue();
        Integer active = _activeToday.getValue();
        
        _stats.postValue(new Stats(
            users != null ? users : 0,
            exercises != null ? exercises : 0,
            accuracy != null ? accuracy : 0,
            active != null ? active : 0
        ));
    }
    
    public static class Stats {
        public final int totalUsers;
        public final int totalExercises;
        public final int avgAccuracy;
        public final int activeToday;
        
        public Stats(int totalUsers, int totalExercises, int avgAccuracy, int activeToday) {
            this.totalUsers = totalUsers;
            this.totalExercises = totalExercises;
            this.avgAccuracy = avgAccuracy;
            this.activeToday = activeToday;
        }
    }
}

