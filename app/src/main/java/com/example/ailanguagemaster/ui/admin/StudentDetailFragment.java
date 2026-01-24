package com.example.ailanguagemaster.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.databinding.FragmentStudentDetailBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class StudentDetailFragment extends Fragment {

    private FragmentStudentDetailBinding binding;
    private StudentDetailViewModel viewModel;
    private String studentId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            studentId = getArguments().getString("studentId");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(StudentDetailViewModel.class);

        setupToolbar();
        observeData();

        if (studentId != null) {
            viewModel.loadStudent(studentId);
        }
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(requireView()).popBackStack());
    }

    private void observeData() {
        viewModel.getStudent().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.tvName.setText(user.getDisplayName());
                binding.tvEmail.setText(user.getEmail());
                binding.chipStatus.setText(user.isLocked() ? "LOCKED" : "ACTIVE");
                binding.chipStatus.setChipBackgroundColorResource(user.isLocked() ? android.R.color.holo_red_dark : android.R.color.holo_green_dark);
            }
        });

        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                binding.tvFinishedCount.setText(String.valueOf(stats.getTotalExercises()));
                binding.tvMasteryLevel.setText("B2"); 
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
