package com.example.ailanguagemaster.ui.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.repository.AuthRepository;
import com.google.firebase.auth.FirebaseUser;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ProfileViewModel extends ViewModel {
    private final AuthRepository authRepository;

    private final MutableLiveData<FirebaseUser> _user = new MutableLiveData<>();
    public LiveData<FirebaseUser> getUser() { return _user; }

    private final MutableLiveData<Boolean> _isUpdateSuccess = new MutableLiveData<>();
    public LiveData<Boolean> isUpdateSuccess() { return _isUpdateSuccess; }

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public LiveData<String> getError() { return _error; }

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>();
    public LiveData<Boolean> isLoading() { return _isLoading; }

    @Inject
    public ProfileViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
        loadUserInfo();
    }

    public void loadUserInfo() {
        _user.setValue(authRepository.getCurrentUser());
    }

    public void updateProfile(String name) {
        _isLoading.setValue(true);
        authRepository.updateProfile(name).addOnCompleteListener(task -> {
            _isLoading.postValue(false);
            if (task.isSuccessful()) {
                _isUpdateSuccess.postValue(true);
                loadUserInfo();
            } else {
                _error.postValue(task.getException() != null ? task.getException().getMessage() : "Update failed");
            }
        });
    }

    public void logout() {
        authRepository.logout();
    }
}
