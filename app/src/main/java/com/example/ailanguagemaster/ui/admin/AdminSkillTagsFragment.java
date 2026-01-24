package com.example.ailanguagemaster.ui.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.data.local.SkillTagEntity;
import com.example.ailanguagemaster.databinding.DialogAddEditSkillTagBinding;
import com.example.ailanguagemaster.databinding.FragmentAdminSkillTagsBinding;
import com.google.android.material.chip.Chip;

import java.util.UUID;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AdminSkillTagsFragment extends Fragment implements SkillTagAdapter.OnSkillTagActionListener {

    private FragmentAdminSkillTagsBinding binding;
    private AdminSkillTagsViewModel viewModel;
    private SkillTagAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminSkillTagsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AdminSkillTagsViewModel.class);

        setupRecyclerView();
        setupSearch();
        setupFilters();
        setupSortButton();
        observeViewModel();

        binding.btnAdd.setOnClickListener(v -> showAddEditDialog(null));
    }

    private void setupRecyclerView() {
        adapter = new SkillTagAdapter(this);
        binding.rvSkillTags.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvSkillTags.setAdapter(adapter);
    }
    
    private void setupSortButton() {
        binding.btnSort.setOnClickListener(v -> {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(
                    new android.view.ContextThemeWrapper(requireContext(), R.style.DarkPopupTheme), v);
            popup.inflate(R.menu.menu_sort_skill_tags);
            
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.sort_name_asc) {
                    viewModel.setSortType(AdminSkillTagsViewModel.SortType.NAME_ASC);
                    binding.tvSortLabel.setText("Tên A-Z");
                } else if (id == R.id.sort_name_desc) {
                    viewModel.setSortType(AdminSkillTagsViewModel.SortType.NAME_DESC);
                    binding.tvSortLabel.setText("Tên Z-A");
                } else if (id == R.id.sort_type) {
                    viewModel.setSortType(AdminSkillTagsViewModel.SortType.TYPE);
                    binding.tvSortLabel.setText("Theo loại");
                } else if (id == R.id.sort_weight) {
                    viewModel.setSortType(AdminSkillTagsViewModel.SortType.WEIGHT);
                    binding.tvSortLabel.setText("Theo BKT");
                }
                return true;
            });
            popup.show();
        });
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chip_all) {
                viewModel.setFilterType("ALL");
            } else if (checkedId == R.id.chip_reading) {
                viewModel.setFilterType("READING");
            } else if (checkedId == R.id.chip_writing) {
                viewModel.setFilterType("WRITING");
            }
        });
    }

    private void observeViewModel() {
        viewModel.getSkillTags().observe(getViewLifecycleOwner(), tags -> {
            adapter.submitList(tags);
            binding.tvCount.setText("DANH SÁCH NHÃN KỸ NĂNG (" + tags.size() + ")");
        });
    }

    private void showAddEditDialog(@Nullable SkillTagEntity tag) {
        DialogAddEditSkillTagBinding dialogBinding = DialogAddEditSkillTagBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(getContext(), R.style.CustomAlertDialog)
                .setView(dialogBinding.getRoot())
                .create();

        // Setup Spinner with dark theme
        String[] types = {"READING", "WRITING"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(getContext(), R.layout.dropdown_item_dark, types);
        dialogBinding.spinnerType.setAdapter(typeAdapter);

        if (tag != null) {
            dialogBinding.tvDialogTitle.setText("Sửa Nhãn Kỹ Năng");
            dialogBinding.etName.setText(tag.getName());
            dialogBinding.spinnerType.setText(tag.getSkillType(), false);
            dialogBinding.etWeight.setText(String.valueOf(tag.getBktWeight()));
        }

        dialogBinding.btnSave.setOnClickListener(v -> {
            String name = dialogBinding.etName.getText().toString();
            String type = dialogBinding.spinnerType.getText().toString();
            String weightStr = dialogBinding.etWeight.getText().toString();

            if (name.isEmpty() || type.isEmpty() || weightStr.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            double weight = Double.parseDouble(weightStr);
            String id = (tag == null) ? UUID.randomUUID().toString() : tag.getId();
            SkillTagEntity newTag = new SkillTagEntity(id, name, type, weight, "active");

            if (tag == null) {
                viewModel.addSkillTag(newTag).addOnSuccessListener(aVoid -> dialog.dismiss());
            } else {
                viewModel.updateSkillTag(newTag).addOnSuccessListener(aVoid -> dialog.dismiss());
            }
        });

        dialogBinding.btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    @Override
    public void onEdit(SkillTagEntity skillTag) {
        showAddEditDialog(skillTag);
    }

    @Override
    public void onDelete(SkillTagEntity skillTag) {
        new AlertDialog.Builder(getContext(), R.style.CustomAlertDialog)
                .setTitle("Xóa nhãn")
                .setMessage("Bạn có chắc chắn muốn xóa nhãn '" + skillTag.getName() + "' không?")
                .setPositiveButton("Xóa", (dialog, which) -> viewModel.deleteSkillTag(skillTag))
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
