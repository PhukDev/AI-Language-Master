package com.example.ailanguagemaster.ui.profile;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.repository.AuthRepository;
import com.example.ailanguagemaster.util.ProfileImageHelper;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ProfileViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final com.example.ailanguagemaster.data.repository.UserRepository userRepository;
    private final ProfileImageHelper profileImageHelper;
    private final FirebaseFirestore firestore;
    private final Executor executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<FirebaseUser> _user = new MutableLiveData<>();
    public LiveData<FirebaseUser> getUser() { return _user; }

    private final MutableLiveData<Boolean> _isUpdateSuccess = new MutableLiveData<>();
    public LiveData<Boolean> isUpdateSuccess() { return _isUpdateSuccess; }

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public LiveData<String> getError() { return _error; }

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>();
    public LiveData<Boolean> isLoading() { return _isLoading; }
    
    private final MutableLiveData<String> _profileImagePath = new MutableLiveData<>();
    public LiveData<String> getProfileImagePath() { return _profileImagePath; }

    @Inject
    public ProfileViewModel(
            AuthRepository authRepository, 
            com.example.ailanguagemaster.data.repository.UserRepository userRepository,
            ProfileImageHelper profileImageHelper) {
        this.authRepository = authRepository;
        this.userRepository = userRepository;
        this.profileImageHelper = profileImageHelper;
        this.firestore = FirebaseFirestore.getInstance();
        loadUserInfo();
    }

    public void loadUserInfo() {
        _user.setValue(authRepository.getCurrentUser());
        
        // Load local profile image
        FirebaseUser user = authRepository.getCurrentUser();
        if (user != null) {
            File imageFile = profileImageHelper.getProfileImageFile(user.getUid());
            if (imageFile != null) {
                _profileImagePath.setValue(imageFile.getAbsolutePath());
            } else {
                // Try to load from Firestore
                loadProfileImageFromFirestore(user.getUid());
            }
        }
    }
    
    private void loadProfileImageFromFirestore(String userId) {
        firestore.collection("users").document(userId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists() && doc.contains("profileImageBase64")) {
                    String base64 = doc.getString("profileImageBase64");
                    if (base64 != null && !base64.isEmpty()) {
                        executor.execute(() -> {
                            String path = profileImageHelper.base64ToImage(base64, userId);
                            if (path != null) {
                                _profileImagePath.postValue(path);
                            }
                        });
                    }
                }
            });
    }
    
    public void uploadProfileImage(Uri imageUri) {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            _error.setValue("Vui lòng đăng nhập");
            return;
        }
        
        _isLoading.setValue(true);
        String userId = user.getUid();
        
        executor.execute(() -> {
            // Save locally
            String localPath = profileImageHelper.saveProfileImage(imageUri, userId);
            if (localPath == null) {
                _error.postValue("Không thể lưu ảnh");
                _isLoading.postValue(false);
                return;
            }
            
            _profileImagePath.postValue(localPath);
            
            // Convert to Base64 and sync to Firestore
            String base64 = profileImageHelper.imageToBase64(userId);
            if (base64 != null) {
                Map<String, Object> update = new HashMap<>();
                update.put("profileImageBase64", base64);
                
                firestore.collection("users").document(userId)
                    .update(update)
                    .addOnSuccessListener(aVoid -> {
                        _isUpdateSuccess.postValue(true);
                        _isLoading.postValue(false);
                    })
                    .addOnFailureListener(e -> {
                        // Local save succeeded, just log the sync error
                        _isLoading.postValue(false);
                        _isUpdateSuccess.postValue(true); // Still show success since local worked
                    });
            } else {
                _isLoading.postValue(false);
                _isUpdateSuccess.postValue(true);
            }
        });
    }

    public void updateProfile(String name) {
        _isLoading.setValue(true);
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            _error.setValue("No user logged in");
            _isLoading.setValue(false);
            return;
        }

        authRepository.updateProfile(name).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                userRepository.updateDisplayName(user.getUid(), name).addOnCompleteListener(dbTask -> {
                    _isLoading.postValue(false);
                    if (dbTask.isSuccessful()) {
                        _isUpdateSuccess.postValue(true);
                        loadUserInfo();
                    } else {
                        _error.postValue("Failed to sync with database");
                    }
                });
            } else {
                _isLoading.postValue(false);
                _error.postValue(task.getException() != null ? task.getException().getMessage() : "Update failed");
            }
        });
    }

    public void logout() {
        authRepository.logout();
    }
}

