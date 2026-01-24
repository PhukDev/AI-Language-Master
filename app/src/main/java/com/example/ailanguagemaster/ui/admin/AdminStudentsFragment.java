package com.example.ailanguagemaster.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.databinding.FragmentAdminStudentsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Admin fragment for managing students.
 */
@AndroidEntryPoint
public class AdminStudentsFragment extends Fragment implements StudentAdapter.OnStudentActionListener {

    private FragmentAdminStudentsBinding binding;
    private AdminStudentsViewModel viewModel;
    private StudentAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminStudentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdminStudentsViewModel.class);

        setupRecyclerView();
        setupFilterChips();
        setupSortButton();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new StudentAdapter(this);
        binding.rvStudents.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvStudents.setAdapter(adapter);
    }
    
    private void setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            
            if (checkedId == R.id.chip_all) {
                viewModel.setFilter(AdminStudentsViewModel.FilterType.ALL);
            } else if (checkedId == R.id.chip_active) {
                viewModel.setFilter(AdminStudentsViewModel.FilterType.ACTIVE);
            } else if (checkedId == R.id.chip_inactive) {
                viewModel.setFilter(AdminStudentsViewModel.FilterType.INACTIVE);
            } else if (checkedId == R.id.chip_locked) {
                viewModel.setFilter(AdminStudentsViewModel.FilterType.LOCKED);
            }
        });
    }
    
    private void setupSortButton() {
        binding.btnSort.setOnClickListener(v -> {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(
                    new android.view.ContextThemeWrapper(requireContext(), R.style.DarkPopupTheme), v);
            popup.inflate(R.menu.menu_sort_students);
            
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.sort_name_asc) {
                    viewModel.setSort(AdminStudentsViewModel.SortType.NAME_ASC);
                    binding.tvSortLabel.setText("Tên A-Z");
                } else if (id == R.id.sort_name_desc) {
                    viewModel.setSort(AdminStudentsViewModel.SortType.NAME_DESC);
                    binding.tvSortLabel.setText("Tên Z-A");
                } else if (id == R.id.sort_newest) {
                    viewModel.setSort(AdminStudentsViewModel.SortType.NEWEST);
                    binding.tvSortLabel.setText("Mới nhất");
                } else if (id == R.id.sort_oldest) {
                    viewModel.setSort(AdminStudentsViewModel.SortType.OLDEST);
                    binding.tvSortLabel.setText("Cũ nhất");
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public void onView(User user) {
        Bundle bundle = new Bundle();
        bundle.putString("studentId", user.getUid());
        Navigation.findNavController(requireView())
                .navigate(R.id.studentDetailFragment, bundle);
    }

    @Override
    public void onEdit(User user) {
        showEditStudentDialog(user);
    }

    @Override
    public void onBlock(User user) {
        String action = user.isLocked() ? "Mở khóa" : "Khóa";
        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
                .setTitle(action + " tài khoản")
                .setMessage("Bạn có chắc chắn muốn " + action.toLowerCase() + " tài khoản của " + user.getDisplayName() + "?")
                .setPositiveButton(action, (dialog, which) -> {
                    if (user.isLocked()) {
                        viewModel.unlockUser(user.getUid());
                    } else {
                        viewModel.lockUser(user.getUid());
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditStudentDialog(User user) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_student, null);
        
        // Find views
        TextInputEditText etDisplayName = dialogView.findViewById(R.id.et_display_name);
        TextInputEditText etEmail = dialogView.findViewById(R.id.et_email);
        AutoCompleteTextView dropdownRole = dialogView.findViewById(R.id.dropdown_role);
        AutoCompleteTextView dropdownStatus = dialogView.findViewById(R.id.dropdown_status);
        android.widget.TextView tvUserId = dialogView.findViewById(R.id.tv_user_id);
        com.google.android.material.button.MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);
        com.google.android.material.button.MaterialButton btnSave = dialogView.findViewById(R.id.btn_save);
        
        // Populate current data
        etDisplayName.setText(user.getDisplayName());
        etEmail.setText(user.getEmail());
        tvUserId.setText("UID: " + user.getUid());
        
        // Setup Role dropdown
        String[] roles = {"user", "admin"};
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(requireContext(), 
                R.layout.dropdown_item_dark, roles);
        dropdownRole.setAdapter(roleAdapter);
        dropdownRole.setText(user.getRole(), false);
        
        // Setup Status dropdown
        String[] statuses = {"active", "locked"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(requireContext(), 
                R.layout.dropdown_item_dark, statuses);
        dropdownStatus.setAdapter(statusAdapter);
        dropdownStatus.setText(user.getStatus() != null ? user.getStatus() : "active", false);
        
        // Create dialog
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setView(dialogView);
        android.app.AlertDialog dialog = builder.create();
        
        // Set transparent background to show our custom background
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        
        // Button click handlers
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        btnSave.setOnClickListener(v -> {
            String newName = etDisplayName.getText() != null ? etDisplayName.getText().toString().trim() : "";
            String newRole = dropdownRole.getText().toString().trim();
            String newStatus = dropdownStatus.getText().toString().trim();
            
            if (newName.isEmpty()) {
                Toast.makeText(requireContext(), "Tên không được để trống", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Update user
            viewModel.updateStudent(user.getUid(), newName, newRole, newStatus);
            Toast.makeText(requireContext(), "Đã cập nhật thông tin học viên", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        
        dialog.show();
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
