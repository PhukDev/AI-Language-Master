package com.example.ailanguagemaster;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.ailanguagemaster.databinding.ActivityMainBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Use standard system bar handling (not edge-to-edge)
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupNavigation();
    }

    private void setupNavigation() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            
            // Connect BottomNavigationView with NavController
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

            // Control visibility of bottom navigation based on current destination
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                int destId = destination.getId();
                
                // Hide bottom nav on login, register, forgot password, and placement test screens
                if (destId == R.id.loginFragment || 
                    destId == R.id.registerFragment || 
                    destId == R.id.forgotPasswordFragment ||
                    destId == R.id.placementTestFragment ||
                    destId == R.id.readingFragment ||
                    destId == R.id.writingFragment) {
                    binding.bottomNavigation.setVisibility(View.GONE);
                } else {
                    binding.bottomNavigation.setVisibility(View.VISIBLE);
                }
            });
        }
    }
}
