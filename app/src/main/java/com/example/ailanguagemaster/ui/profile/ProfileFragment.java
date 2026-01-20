package com.example.ailanguagemaster.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.databinding.FragmentProfileBinding;
import com.google.firebase.auth.FirebaseUser;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        setupUI();
        setupObservers();
        setupClickListeners();
    }

    private void setupUI() {
        // Setup Goal Spinner
        String[] goals = {"IELTS 6.5", "IELTS 7.0", "IELTS 7.5", "IELTS 8.0", "TOEIC 700+", "TOEIC 900+"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, goals);
        binding.spinnerGoal.setAdapter(adapter);
    }

    private void setupObservers() {
        viewModel.getUser().observe(getViewLifecycleOwner(), this::updateUserInfo);

        viewModel.isUpdateSuccess().observe(getViewLifecycleOwner(), success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(requireContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.btnSave.setEnabled(!isLoading);
            binding.btnSave.setText(isLoading ? "Đang lưu..." : "Lưu thay đổi");
        });
    }

    private void updateUserInfo(FirebaseUser user) {
        if (user == null) {
            Navigation.findNavController(requireView()).popBackStack();
            return;
        }

        binding.etName.setText(user.getDisplayName());
        binding.etEmail.setText(user.getEmail());

        // Load profile photo if available
        if (user.getPhotoUrl() != null) {
            // For now, use Glide or Picasso if available, otherwise use default
            // Glide.with(this).load(user.getPhotoUrl()).into(binding.ivProfileLarge);
        }
    }

    private void setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> 
            Navigation.findNavController(requireView()).popBackStack()
        );

        binding.btnSave.setOnClickListener(v -> {
            String name = binding.etName.getText().toString().trim();
            if (name.isEmpty()) {
                binding.etName.setError("Vui lòng nhập tên");
                return;
            }
            viewModel.updateProfile(name);
        });

        binding.btnLogout.setOnClickListener(v -> {
            viewModel.logout();
            Navigation.findNavController(requireView()).navigate(R.id.loginFragment);
        });

        binding.fabChangePhoto.setOnClickListener(v -> 
            Toast.makeText(requireContext(), "Tính năng đổi ảnh sẽ được cập nhật sau.", Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
