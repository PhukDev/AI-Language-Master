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
import com.example.ailanguagemaster.databinding.FragmentRegisterBinding;

import dagger.hilt.android.AndroidEntryPoint;

import android.content.Intent;
import com.example.ailanguagemaster.ui.admin.AdminActivity;

@AndroidEntryPoint
public class RegisterFragment extends Fragment {
    private FragmentRegisterBinding binding;
    private AuthViewModel authViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.registerButton.setOnClickListener(v -> {
            String email = binding.emailEditText.getText().toString();
            String password = binding.passwordEditText.getText().toString();
            if (!email.isEmpty() && !password.isEmpty()) {
                authViewModel.register(email, password);
            } else {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });

        binding.goToLogin.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_registerFragment_to_loginFragment)
        );

        // Observe full user profile for role-based navigation
        authViewModel.getUserProfile().observe(getViewLifecycleOwner(), user -> {
            if (user != null && !requireActivity().isFinishing()) {
                if (user.isAdmin()) {
                    // Navigate to AdminActivity and clear stack
                    Intent intent = new Intent(requireContext(), AdminActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                } else {
                    // Navigate to regular Dashboard
                    Navigation.findNavController(view).navigate(R.id.dashboardFragment);
                }
            }
        });

        authViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.loadingSpinner.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.registerButton.setEnabled(!isLoading);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
