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
 * Admin fragment for managing students.
 */
@AndroidEntryPoint
public class AdminStudentsFragment extends Fragment {

    private com.example.ailanguagemaster.databinding.FragmentAdminStudentsBinding binding;
    private AdminStudentsViewModel viewModel;
    private StudentAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = com.example.ailanguagemaster.databinding.FragmentAdminStudentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new androidx.lifecycle.ViewModelProvider(this).get(AdminStudentsViewModel.class);

        setupRecyclerView();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new StudentAdapter();
        binding.rvStudents.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        binding.rvStudents.setAdapter(adapter);
    }

    private void observeData() {
        viewModel.getStudents().observe(getViewLifecycleOwner(), users -> {
            if (users != null) {
                adapter.submitList(users);
                binding.tvListHeader.setText("DANH SÁCH HỌC VIÊN (" + users.size() + ")");
            }
        });
        
        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                binding.tvTotalStudents.setText(String.valueOf(stats.total));
                binding.tvActiveStudents.setText(String.valueOf(stats.active));
                binding.tvInactiveStudents.setText(String.valueOf(stats.inactive));
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
