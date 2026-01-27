package com.example.ailanguagemaster.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.data.repository.AuthRepository;
import com.example.ailanguagemaster.data.repository.UserRepository;
import com.google.firebase.auth.FirebaseUser;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class AuthViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final UserRepository userRepository;

    private final MutableLiveData<FirebaseUser> _user = new MutableLiveData<>();
    public LiveData<FirebaseUser> getUser() { return _user; }

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public LiveData<String> getError() { return _error; }

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> isLoading() { return _isLoading; }

    private final MutableLiveData<Boolean> _isAdmin = new MutableLiveData<>(false);
    public LiveData<Boolean> isAdmin() { return _isAdmin; }

    private final MutableLiveData<User> _userProfile = new MutableLiveData<>();
    public LiveData<User> getUserProfile() { return _userProfile; }

    @Inject
    public AuthViewModel(AuthRepository authRepository, UserRepository userRepository) {
        this.authRepository = authRepository;
        this.userRepository = userRepository;
        
        FirebaseUser currentUser = authRepository.getCurrentUser();
        _user.setValue(currentUser);
        
        // Removed loadUserData from constructor to prevent startup crash
    }

    /**
     * Load user data and role. Call this from fragments.
     */
    public void syncUserRole() {
        FirebaseUser currentUser = authRepository.getCurrentUser();
        if (currentUser != null) {
            loadUserData(currentUser);
        }
    }

    public void login(String email, String password) {
        _isLoading.setValue(true);
        authRepository.login(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    
                    // Check if user is locked before allowing access
                    if (firebaseUser != null) {
                        checkUserStatusAndProceed(firebaseUser);
                    } else {
                        _isLoading.setValue(false);
                    }
                })
                .addOnFailureListener(e -> {
                    _error.setValue(e.getMessage());
                    _isLoading.setValue(false);
                });
    }
    
    private void checkUserStatusAndProceed(FirebaseUser firebaseUser) {
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("users")
            .document(firebaseUser.getUid())
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String status = documentSnapshot.getString("status");
                    if ("locked".equals(status)) {
                        // User is locked - logout and show error
                        authRepository.logout();
                        _user.setValue(null);
                        _error.setValue("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
                        _isLoading.setValue(false);
                        return;
                    }
                }
                // User is not locked - proceed with login
                _user.setValue(firebaseUser);
                loadUserData(firebaseUser);
                _isLoading.setValue(false);
            })
            .addOnFailureListener(e -> {
                // If we can't check status, proceed (new user or network issue)
                _user.setValue(firebaseUser);
                loadUserData(firebaseUser);
                _isLoading.setValue(false);
            });
    }

    public com.google.android.gms.tasks.Task<Void> sendPasswordResetEmail(String email) {
        return authRepository.sendPasswordResetEmail(email);
    }

    public void register(String email, String password) {
        _isLoading.setValue(true);
        authRepository.register(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    _user.setValue(firebaseUser);
                    
                    // Create new user profile with default role
                    if (firebaseUser != null) {
                        loadUserData(firebaseUser);
                    }
                    _isLoading.setValue(false);
                })
                .addOnFailureListener(e -> {
                    _error.setValue(e.getMessage());
                    _isLoading.setValue(false);
                });
    }

    public void logout() {
        authRepository.logout();
        userRepository.clearCache();
        _user.setValue(null);
        _isAdmin.setValue(false);
        _userProfile.setValue(null);
    }

    private void loadUserData(FirebaseUser firebaseUser) {
        userRepository.createOrUpdateUser(firebaseUser, user -> {
            if (user != null) {
                _isAdmin.postValue(user.isAdmin());
                _userProfile.postValue(user);
            }
        });
    }

    /**
     * Check if current user is admin.
     */
    public boolean isCurrentUserAdmin() {
        return userRepository.isCurrentUserAdmin();
    }

    /**
     * Get cached user data.
     */
    public User getCachedUser() {
        return userRepository.getCachedUser();
    }
}
