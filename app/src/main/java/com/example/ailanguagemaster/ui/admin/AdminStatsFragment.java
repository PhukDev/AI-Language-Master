package com.example.ailanguagemaster.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ailanguagemaster.R;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Admin fragment for system statistics.
 */
@AndroidEntryPoint
public class AdminStatsFragment extends Fragment {

    private com.example.ailanguagemaster.databinding.FragmentAdminStatsBinding binding;
    private AdminStatsViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = com.example.ailanguagemaster.databinding.FragmentAdminStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new androidx.lifecycle.ViewModelProvider(this).get(AdminStatsViewModel.class);
        
        setupTabListener();
        viewModel.refresh(); // Trigger sync and load
        
        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                // Total Users
                binding.tvTotalUsers.setText(String.format("%,d", stats.totalUsers));
                
                // Total Exercises (shown as "Hoàn thành bài")
                binding.tvCompletionRate.setText(String.format("%,d", stats.totalExercises));
                
                // Average Accuracy (shown as "Trình độ TB")
                binding.tvAvgLevel.setText(stats.avgAccuracy + "%");
                
                // Active Today (shown as "Hoạt động")
                binding.tvAiFeedback.setText(String.valueOf(stats.activeToday));

                // Populate CEFR Distribution
                populateCefrDistribution(stats.cefrDistribution, stats.totalUsers);
            }
        });
    }

    private void setupTabListener() {
        binding.tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                int position = tab.getPosition();
                AdminStatsViewModel.TimePeriod period;
                switch (position) {
                    case 1: // 7 ngày qua
                        period = AdminStatsViewModel.TimePeriod.LAST_7_DAYS;
                        break;
                    case 2: // Hôm nay
                        period = AdminStatsViewModel.TimePeriod.TODAY;
                        break;
                    default: // 30 ngày qua
                        period = AdminStatsViewModel.TimePeriod.LAST_30_DAYS;
                        break;
                }
                viewModel.setTimePeriod(period);
            }

            @Override
            public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });
    }

    private void populateCefrDistribution(java.util.Map<String, Integer> dist, int totalUsers) {
        if (dist == null || binding == null) return;
        
        binding.containerCefr.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        
        String[] levels = {"A1", "A2", "B1", "B2", "C1"};
        String[] labels = {"Sơ cấp - Beginner", "Sơ cấp - Elementary", "Trung cấp - Intermediate", "Trên trung cấp - Upper Inter", "Cao cấp - Advanced"};
        
        for (int i = 0; i < levels.length; i++) {
            String level = levels[i];
            int count = dist.containsKey(level) ? dist.get(level) : 0;
            int percent = totalUsers > 0 ? (count * 100 / totalUsers) : 0;
            
            View itemView = inflater.inflate(R.layout.item_stats_progress_bar, binding.containerCefr, false);
            
            android.widget.TextView tvLabel = itemView.findViewById(R.id.tv_label);
            android.widget.TextView tvValue = itemView.findViewById(R.id.tv_value);
            android.widget.ProgressBar progressBar = itemView.findViewById(R.id.progress_bar);
            
            tvLabel.setText(level + " - " + labels[i]);
            tvValue.setText(percent + "% (" + count + ")");
            progressBar.setProgress(percent);
            
            binding.containerCefr.addView(itemView);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

