package com.example.ailanguagemaster.data.repository;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.ailanguagemaster.data.local.UserDao;
import com.example.ailanguagemaster.data.model.User;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Repository for User data with role management.
 * Syncs between Room (local) and Firestore (remote).
 */
@Singleton
public class UserRepository {
    
    private static final String TAG = "UserRepository";
    private static final String COLLECTION_USERS = "users";
    
    private final UserDao userDao;
    private final FirebaseFirestore firestore;
    private final Executor executor;
    
    // Cached current user for quick access
    private User cachedUser = null;
    
    @Inject
    public UserRepository(UserDao userDao, FirebaseFirestore firestore) {
        this.userDao = userDao;
        this.firestore = firestore;
        this.executor = Executors.newSingleThreadExecutor();
    }
    
    /**
     * Create or update user profile after login/registration.
     */
    public void createOrUpdateUser(@NonNull FirebaseUser firebaseUser, UserCallback callback) {
        String uid = firebaseUser.getUid();
        
        // First, check Firestore for existing user data
        firestore.collection(COLLECTION_USERS).document(uid).get()
            .addOnSuccessListener(documentSnapshot -> {
                User user;
                if (documentSnapshot.exists()) {
                    // User exists in Firestore, load their data
                    try {
                        user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            user.setLastLoginAt(System.currentTimeMillis());
                            // Sanitize fields for Room (prevent null binding crashes)
                            if (user.getDisplayName() == null) user.setDisplayName("");
                            if (user.getEmail() == null) user.setEmail("");
                            if (user.getRole() == null) user.setRole(User.ROLE_USER);
                            if (user.getStatus() == null) user.setStatus(User.STATUS_ACTIVE);
                        }
                    } catch (RuntimeException e) {
                        Log.e(TAG, "Error deserializing user data", e);
                        user = null; // Fallback to recreate logic below
                    }

                    if (user == null) {
                        // Handle case where object mapping fails or user is null
                        user = new User(uid);
                        user.setEmail(firebaseUser.getEmail());
                        String displayName = firebaseUser.getDisplayName();
                        user.setDisplayName(displayName != null ? displayName : "User");
                        user.setRole(User.ROLE_USER);
                        saveUserToFirestore(user);
                    }
                } else {
                    // New user, create profile with default role
                    user = new User(uid);
                    String email = firebaseUser.getEmail();
                    String displayName = firebaseUser.getDisplayName();
                    user.setEmail(email != null ? email : "");
                    user.setDisplayName(displayName != null ? displayName : "User");
                    user.setRole(User.ROLE_USER);
                    user.setStatus(User.STATUS_ACTIVE);
                    
                    // Save to Firestore
                    saveUserToFirestore(user);
                }
                
                // Sanitize before Room insert (prevent NullPointerException)
                if (user != null) {
                    if (user.getEmail() == null) user.setEmail("");
                    if (user.getDisplayName() == null) user.setDisplayName("User");
                    if (user.getRole() == null) user.setRole(User.ROLE_USER);
                    if (user.getStatus() == null) user.setStatus(User.STATUS_ACTIVE);
                    
                    cachedUser = user;
                    final User finalUser = user;
                    executor.execute(() -> {
                        userDao.insertUser(finalUser);
                        if (callback != null) {
                            callback.onUserLoaded(finalUser);
                        }
                    });
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Failed to fetch user from Firestore", e);
                // Fallback to local cache
                executor.execute(() -> {
                    User localUser = userDao.getUserById(uid);
                    if (localUser == null) {
                        // Create new user locally
                        localUser = new User(uid);
                        localUser.setEmail(firebaseUser.getEmail());
                        localUser.setDisplayName(firebaseUser.getDisplayName());
                        userDao.insertUser(localUser);
                    }
                    cachedUser = localUser;
                    if (callback != null) {
                        callback.onUserLoaded(localUser);
                    }
                });
            });
    }
    
    /**
     * Save user data to Firestore.
     */
    private void saveUserToFirestore(User user) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("uid", user.getUid());
        userData.put("email", user.getEmail());
        userData.put("displayName", user.getDisplayName());
        userData.put("role", user.getRole());
        userData.put("status", user.getStatus() != null ? user.getStatus() : User.STATUS_ACTIVE);
        userData.put("createdAt", user.getCreatedAt());
        userData.put("lastLoginAt", user.getLastLoginAt());
        
        firestore.collection(COLLECTION_USERS).document(user.getUid())
            .set(userData)
            .addOnSuccessListener(aVoid -> Log.d(TAG, "User saved to Firestore"))
            .addOnFailureListener(e -> Log.e(TAG, "Failed to save user to Firestore", e));
    }
    
    /**
     * Check if current cached user is admin.
     */
    public boolean isCurrentUserAdmin() {
        return cachedUser != null && cachedUser.isAdmin();
    }
    
    /**
     * Get cached user.
     */
    public User getCachedUser() {
        return cachedUser;
    }
    
    /**
     * Get user by ID from local database.
     */
    public void getUserById(String uid, UserCallback callback) {
        executor.execute(() -> {
            User user = userDao.getUserById(uid);
            if (callback != null) {
                callback.onUserLoaded(user);
            }
        });
    }
    
    /**
     * Check if a specific user is admin (async).
     */
    public void isAdmin(String uid, AdminCheckCallback callback) {
        executor.execute(() -> {
            String role = userDao.getUserRole(uid);
            boolean isAdmin = User.ROLE_ADMIN.equals(role);
            if (callback != null) {
                callback.onResult(isAdmin);
            }
        });
    }
    
    /**
     * Update user role (admin only operation).
     */
    public Task<Void> updateUserRole(String uid, String newRole) {
        // Update in Firestore
        return firestore.collection(COLLECTION_USERS).document(uid)
            .update("role", newRole)
            .addOnSuccessListener(aVoid -> {
                // Update local cache
                executor.execute(() -> {
                    userDao.updateUserRole(uid, newRole);
                    if (cachedUser != null && cachedUser.getUid().equals(uid)) {
                        cachedUser.setRole(newRole);
                    }
                });
            });
    }

    /**
     * Lock user account (admin only).
     */
    public Task<Void> lockUser(String uid) {
        return updateUserStatus(uid, User.STATUS_LOCKED);
    }

    /**
     * Unlock user account (admin only).
     */
    public Task<Void> unlockUser(String uid) {
        return updateUserStatus(uid, User.STATUS_ACTIVE);
    }

    private Task<Void> updateUserStatus(String uid, String status) {
        return firestore.collection(COLLECTION_USERS).document(uid)
            .update("status", status)
            .addOnSuccessListener(aVoid -> {
                executor.execute(() -> {
                    userDao.updateUserStatus(uid, status);
                    if (cachedUser != null && cachedUser.getUid().equals(uid)) {
                        cachedUser.setStatus(status);
                    }
                });
            });
    }
    
    /**
     * Clear cached user on logout.
     */
    public void clearCache() {
        cachedUser = null;
    }
    
    // Callbacks
    public interface UserCallback {
        void onUserLoaded(User user);
    }
    
    /**
     * Get all students (non-admin users) as LiveData.
     */
    public androidx.lifecycle.LiveData<java.util.List<User>> getAllStudents() {
        return userDao.getAllStudents();
    }
    
    /**
     * Get all users (including admins) as LiveData.
     */
    public androidx.lifecycle.LiveData<java.util.List<User>> getAllUsers() {
        return userDao.getAllUsers();
    }
    
    /**
     * Sync all users from Firestore (Admin only).
     */
    public void syncAllUsers() {
        firestore.collection(COLLECTION_USERS).get()
            .addOnSuccessListener(querySnapshot -> {
                if (!querySnapshot.isEmpty()) {
                    executor.execute(() -> {
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            try {
                                User user = doc.toObject(User.class);
                                if (user != null) {
                                    // Sanitize
                                    if (user.getDisplayName() == null) user.setDisplayName("");
                                    if (user.getEmail() == null) user.setEmail("");
                                    if (user.getRole() == null) user.setRole(User.ROLE_USER);
                                    if (user.getStatus() == null) user.setStatus(User.STATUS_ACTIVE);
                                    
                                    userDao.insertUser(user);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error syncing user: " + doc.getId(), e);
                            }
                        }
                    });
                }
            })
            .addOnFailureListener(e -> Log.e(TAG, "Failed to sync all users", e));
    }

    /**
     * Update user display name in Firestore and Room.
     */
    public Task<Void> updateDisplayName(String uid, String newName) {
        return firestore.collection(COLLECTION_USERS).document(uid)
            .update("displayName", newName)
            .addOnSuccessListener(aVoid -> {
                executor.execute(() -> {
                    User user = userDao.getUserById(uid);
                    if (user != null) {
                        user.setDisplayName(newName);
                        userDao.updateUser(user);
                    }
                    if (cachedUser != null && cachedUser.getUid().equals(uid)) {
                        cachedUser.setDisplayName(newName);
                    }
                });
            });
    }

    /**
     * Mark placement test as completed for a user.
     * Updates both Firestore and local Room.
     */
    public void markPlacementTestCompleted(String uid) {
        firestore.collection(COLLECTION_USERS).document(uid)
            .update("hasCompletedPlacementTest", true)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Placement test marked as completed in Firestore");
            })
            .addOnFailureListener(e -> Log.e(TAG, "Failed to update placement test status in Firestore", e));
        
        executor.execute(() -> {
            User user = userDao.getUserById(uid);
            if (user != null) {
                user.setHasCompletedPlacementTest(true);
                userDao.updateUser(user);
            }
            if (cachedUser != null && cachedUser.getUid().equals(uid)) {
                cachedUser.setHasCompletedPlacementTest(true);
            }
        });
    }

    public interface AdminCheckCallback {
        void onResult(boolean isAdmin);
    }
}
