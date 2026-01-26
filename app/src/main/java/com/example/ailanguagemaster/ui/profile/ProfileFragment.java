package com.example.ailanguagemaster.ui.profile;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.databinding.FragmentProfileBinding;
import com.google.firebase.auth.FirebaseUser;

import java.io.File;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private ProfileViewModel viewModel;
    
    // Image picker launcher
    private final ActivityResultLauncher<String> pickImage = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    viewModel.uploadProfileImage(uri);
                }
            }
    );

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
            binding.fabChangePhoto.setEnabled(!isLoading);
            binding.btnSave.setText(isLoading ? "Đang lưu..." : "Lưu thay đổi");
        });
        
        // Observe profile image changes
        viewModel.getProfileImagePath().observe(getViewLifecycleOwner(), this::loadProfileImage);
    }

    private void updateUserInfo(FirebaseUser user) {
        if (user == null) {
            Navigation.findNavController(requireView()).popBackStack();
            return;
        }

        binding.etName.setText(user.getDisplayName());
        binding.etEmail.setText(user.getEmail());
    }
    
    private void loadProfileImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) return;
        
        try {
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
                if (bitmap != null) {
                    binding.ivProfileLarge.setImageBitmap(bitmap);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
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

        // Open image picker when clicking change photo button
        binding.fabChangePhoto.setOnClickListener(v -> pickImage.launch("image/*"));
        
        // Also allow clicking on the profile image itself
        binding.ivProfileLarge.setOnClickListener(v -> pickImage.launch("image/*"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

