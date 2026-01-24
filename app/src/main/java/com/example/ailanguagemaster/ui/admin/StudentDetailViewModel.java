package com.example.ailanguagemaster.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.data.repository.UserRepository;
import com.example.ailanguagemaster.data.repository.UserStatsRepository;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class StudentDetailViewModel extends ViewModel {

    private final UserRepository userRepository;
    private final UserStatsRepository userStatsRepository;

    private final MutableLiveData<User> student = new MutableLiveData<>();
    private final MutableLiveData<UserStats> stats = new MutableLiveData<>();

    @Inject
    public StudentDetailViewModel(UserRepository userRepository, UserStatsRepository userStatsRepository) {
        this.userRepository = userRepository;
        this.userStatsRepository = userStatsRepository;
    }

    public void loadStudent(String uid) {
        userRepository.getUserById(uid, student::postValue);
        userStatsRepository.getUserStats(uid, userStats -> stats.postValue(userStats));
    }

    public LiveData<User> getStudent() {
        return student;
    }

    public LiveData<UserStats> getStats() {
        return stats;
    }
}
