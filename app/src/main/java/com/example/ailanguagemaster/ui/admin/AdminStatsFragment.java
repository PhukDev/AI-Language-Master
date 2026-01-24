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
        
        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                binding.tvTotalUsers.setText(String.format("%,d", stats.totalUsers));
                // Bind other stats if/when available
                // binding.tvCompletionRate.setText(stats.completionRate);
                // binding.tvAvgLevel.setText(stats.avgLevel);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
