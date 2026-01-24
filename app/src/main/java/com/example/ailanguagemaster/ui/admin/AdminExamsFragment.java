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
 * Admin fragment for managing exams.
 */
@AndroidEntryPoint
public class AdminExamsFragment extends Fragment implements ExamAdapter.OnExamActionListener {

    private com.example.ailanguagemaster.databinding.FragmentAdminExamsBinding binding;
    private AdminExamsViewModel viewModel;
    private ExamAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = com.example.ailanguagemaster.databinding.FragmentAdminExamsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new androidx.lifecycle.ViewModelProvider(this).get(AdminExamsViewModel.class);

        setupRecyclerView();
        setupFilters();
        setupSearch();
        setupSortButton();
        setupFAB();
        observeData();
    }

    private void setupFAB() {
        binding.btnAddExam.setOnClickListener(v -> showAddEditDialog(null));
    }
    
    private void setupSortButton() {
        binding.btnSort.setOnClickListener(v -> {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(
                    new android.view.ContextThemeWrapper(requireContext(), R.style.DarkPopupTheme), v);
            popup.inflate(R.menu.menu_sort_exams);
            
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.sort_name_asc) {
                    viewModel.setSortType(AdminExamsViewModel.SortType.NAME_ASC);
                    binding.tvSortLabel.setText("Tên A-Z");
                } else if (id == R.id.sort_name_desc) {
                    viewModel.setSortType(AdminExamsViewModel.SortType.NAME_DESC);
                    binding.tvSortLabel.setText("Tên Z-A");
                } else if (id == R.id.sort_newest) {
                    viewModel.setSortType(AdminExamsViewModel.SortType.NEWEST);
                    binding.tvSortLabel.setText("Mới nhất");
                } else if (id == R.id.sort_duration) {
                    viewModel.setSortType(AdminExamsViewModel.SortType.TYPE);
                    binding.tvSortLabel.setText("Theo loại");
                }
                return true;
            });
            popup.show();
        });
    }

    private void showAddEditDialog(@Nullable com.example.ailanguagemaster.data.local.ExerciseEntity exercise) {
        AddEditExamDialog dialog = AddEditExamDialog.newInstance(exercise);
        dialog.setOnSaveListener((updatedExercise, isNew) -> {
            if (isNew) {
                viewModel.addExercise(updatedExercise);
            } else {
                viewModel.updateExercise(updatedExercise);
            }
        });
        dialog.show(getChildFragmentManager(), "AddEditExamDialog");
    }

    @Override
    public void onEdit(com.example.ailanguagemaster.data.local.ExerciseEntity exercise) {
        showAddEditDialog(exercise);
    }

    @Override
    public void onDelete(com.example.ailanguagemaster.data.local.ExerciseEntity exercise) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xóa đề thi")
                .setMessage("Bạn có chắc chắn muốn xóa đề thi '" + exercise.getTitle() + "'? Hành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> viewModel.deleteExercise(exercise))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void setupRecyclerView() {
        adapter = new ExamAdapter(this);
        binding.rvExams.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        binding.rvExams.setAdapter(adapter);
    }

    private void setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_all) {
                viewModel.setTypeFilter("ALL");
            } else if (id == R.id.chip_reading) {
                viewModel.setTypeFilter("READING");
            } else if (id == R.id.chip_writing) {
                viewModel.setTypeFilter("WRITING");
            }
            // Add other chips if necessary
        });
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void observeData() {
        viewModel.getExercises().observe(getViewLifecycleOwner(), exercises -> {
            if (exercises != null) {
                adapter.submitList(exercises);
                binding.tvListHeader.setText("DANH SÁCH BÀI TẬP (" + exercises.size() + ")");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
