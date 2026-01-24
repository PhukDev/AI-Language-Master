package com.example.ailanguagemaster.ui.admin;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.databinding.ActivityAdminBinding;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Admin Activity for CMS features.
 * Accessible only to users with admin role.
 */
@AndroidEntryPoint
public class AdminActivity extends AppCompatActivity {
    
    private ActivityAdminBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        binding = ActivityAdminBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupNavigation();
    }

    private void setupNavigation() {
        // Setup Toolbar
        binding.adminToolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                logout();
                return true;
            }
            return false;
        });

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.admin_nav_host_fragment);
        
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            if (navController != null && binding.adminBottomNavigation != null) {
                NavigationUI.setupWithNavController(binding.adminBottomNavigation, navController);
            }
        }
    }

    private void logout() {
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
        
        // Return to MainActivity/Login
        android.content.Intent intent = new android.content.Intent(this, com.example.ailanguagemaster.MainActivity.class);
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}
