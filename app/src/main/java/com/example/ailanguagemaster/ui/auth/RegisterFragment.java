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

@AndroidEntryPoint
public class RegisterFragment extends Fragment {
    private FragmentRegisterBinding binding;
    private AuthViewModel authViewModel;
    private boolean isRegistering = false;  // Flag to track registration in progress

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
                isRegistering = true;  // Set flag before registering
                authViewModel.register(email, password);
            } else {
                Toast.makeText(getContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            }
        });

        binding.goToLogin.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_registerFragment_to_loginFragment)
        );

        // Observe FirebaseUser - navigate to dashboard when registration succeeds
        authViewModel.getUser().observe(getViewLifecycleOwner(), firebaseUser -> {
            // Only navigate if we were actually registering
            if (isRegistering && firebaseUser != null) {
                isRegistering = false;  // Reset flag
                navigateToDashboard();
            }
        });

        authViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && isRegistering) {
                isRegistering = false;  // Reset flag on error
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });

        authViewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (binding != null) {
                binding.loadingSpinner.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                binding.registerButton.setEnabled(!isLoading);
            }
        });
    }
    
    private void navigateToDashboard() {
        if (isAdded() && getView() != null && !requireActivity().isFinishing()) {
            try {
                // New users should go to Placement Test first
                Navigation.findNavController(getView()).navigate(R.id.action_registerFragment_to_placementTestFragment);
            } catch (Exception e) {
                android.util.Log.e("RegisterFragment", "Navigation failed", e);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
