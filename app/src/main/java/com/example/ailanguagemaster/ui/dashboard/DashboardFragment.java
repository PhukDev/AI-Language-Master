package com.example.ailanguagemaster.ui.dashboard;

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
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.databinding.FragmentDashboardBinding;
import com.google.firebase.auth.FirebaseAuth;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        setupStaticUI();
        setupObservers();
        setupClickListeners();
    }

    private void setupStaticUI() {
        boolean isGuest = FirebaseAuth.getInstance().getCurrentUser() == null;
        if (isGuest) {
            binding.tvGreeting.setText("Chào bạn,");
            binding.tvUsername.setText("Khách 👋");
            binding.ivProfile.setImageResource(android.R.drawable.ic_menu_help);
            binding.cardGuestBanner.setVisibility(View.VISIBLE);
        } else {
            String name = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();
            binding.tvUsername.setText((name != null && !name.isEmpty() ? name : "Người dùng") + " 👋");
        }
    }

    private void setupObservers() {
        viewModel.getGreeting().observe(getViewLifecycleOwner(), greeting -> 
            binding.tvGreeting.setText(greeting)
        );

        viewModel.getMasteryList().observe(getViewLifecycleOwner(), masteryList -> 
            binding.masteryRadarView.setData(masteryList, viewModel.getSkillLabels().getValue())
        );

        viewModel.getUserStats().observe(getViewLifecycleOwner(), this::updateStatsUI);
    }

    private void updateStatsUI(UserStats stats) {
        if (stats == null) return;

        // Main Stats
        binding.tvTotalExercises.setText(String.valueOf(stats.getTotalExercises()));
        binding.tvTotalHours.setText(String.format("%.1fh", stats.getTotalHours()));
        binding.tvAccuracy.setText(stats.getAccuracy() + "%");

        // Daily Goal
        int progress = (int) (((float) stats.getCompletedToday() / stats.getDailyGoal()) * 100);
        binding.progressDailyGoal.setProgress(progress);
        binding.tvDailyGoalCount.setText(stats.getCompletedToday() + "/" + stats.getDailyGoal());

        if (stats.getCompletedToday() >= stats.getDailyGoal()) {
            binding.tvDailyGoalDesc.setText("Tuyệt vời! Bạn đã hoàn thành mục tiêu hôm nay.");
        } else {
            int remaining = stats.getDailyGoal() - stats.getCompletedToday();
            binding.tvDailyGoalDesc.setText("Hoàn thành thêm " + remaining + " bài tập nữa!");
        }
    }

    private void setupClickListeners() {
        binding.btnRegisterPrompt.setOnClickListener(v -> 
            Navigation.findNavController(requireView()).navigate(R.id.action_dashboardFragment_to_registerFragment)
        );

        binding.cardRecWriting.setOnClickListener(v -> 
            Navigation.findNavController(requireView()).navigate(R.id.action_dashboardFragment_to_writingTopicListFragment)
        );

        binding.cardRecReading.setOnClickListener(v -> 
            Navigation.findNavController(requireView()).navigate(R.id.action_dashboardFragment_to_readingTopicListFragment)
        );

        // Navigate to Profile when clicking on avatar
        binding.ivProfile.setOnClickListener(v -> {
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                Navigation.findNavController(requireView()).navigate(R.id.action_dashboardFragment_to_profileFragment);
            } else {
                Navigation.findNavController(requireView()).navigate(R.id.action_dashboardFragment_to_registerFragment);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
