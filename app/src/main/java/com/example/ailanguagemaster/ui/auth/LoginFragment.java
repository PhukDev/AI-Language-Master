package com.example.ailanguagemaster.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.databinding.FragmentLoginBinding;

import dagger.hilt.android.AndroidEntryPoint;

import android.content.Intent;
import com.example.ailanguagemaster.ui.admin.AdminActivity;

@AndroidEntryPoint
public class LoginFragment extends Fragment {
    private FragmentLoginBinding binding;
    private AuthViewModel authViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Sync user role if already logged in
        authViewModel.syncUserRole();

        binding.loginButton.setOnClickListener(v -> {
            String email = binding.emailEditText.getText().toString();
            String password = binding.passwordEditText.getText().toString();
            if (!email.isEmpty() && !password.isEmpty()) {
                authViewModel.login(email, password);
            } else {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });

        binding.goToRegister.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_loginFragment_to_registerFragment)
        );

        binding.btnGuestMode.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_loginFragment_to_placementTestFragment)
        );

        binding.tvForgotPassword.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_loginFragment_to_forgotPasswordFragment)
        );

        // Observe full user profile for role-based navigation
        // Observe full user profile for role-based logic
        authViewModel.getUserProfile().observe(getViewLifecycleOwner(), user -> {
            if (user != null && !requireActivity().isFinishing()) {
                // User is logged in
                showLoggedInState(user);
            } else {
                // User is not logged in / logged out
                showLoginForm();
            }
        });
        
        binding.btnContinue.setOnClickListener(v -> {
            com.example.ailanguagemaster.data.model.User user = authViewModel.getUserProfile().getValue();
            if (user != null) {
                navigateBasedOnRole(user);
            }
        });
        
        binding.btnSwitchAccount.setOnClickListener(v -> {
            authViewModel.logout();
            showLoginForm();
        });

        // Observe errors
        authViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });

        // Observe loading state
        authViewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.loadingSpinner.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.loginButton.setEnabled(!isLoading);
        });
    }

    private void showLoggedInState(com.example.ailanguagemaster.data.model.User user) {
        binding.layoutLoginForm.setVisibility(View.GONE);
        binding.layoutLoggedIn.setVisibility(View.VISIBLE);
        binding.tvCurrentEmail.setText(user.getEmail());
    }

    private void showLoginForm() {
        binding.layoutLoginForm.setVisibility(View.VISIBLE);
        binding.layoutLoggedIn.setVisibility(View.GONE);
        binding.emailEditText.setText("");
        binding.passwordEditText.setText("");
        binding.loadingSpinner.setVisibility(View.GONE);
    }

    private void navigateBasedOnRole(com.example.ailanguagemaster.data.model.User user) {
        if (user.isAdmin()) {
            // Navigate to AdminActivity and clear stack
            Intent intent = new Intent(requireContext(), AdminActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        } else {
            // Check if user has completed placement test
            if (user.isHasCompletedPlacementTest()) {
                // Navigate to Dashboard
                Navigation.findNavController(requireView()).navigate(R.id.action_loginFragment_to_dashboardFragment);
            } else {
                // Navigate to Placement Test
                Navigation.findNavController(requireView()).navigate(R.id.action_loginFragment_to_placementTestFragment);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
