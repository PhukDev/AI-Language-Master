package com.example.ailanguagemaster.ui.admin;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ailanguagemaster.data.model.User;
import com.example.ailanguagemaster.databinding.ItemAdminStudentBinding;

public class StudentAdapter extends ListAdapter<User, StudentAdapter.StudentViewHolder> {

    public StudentAdapter() {
        super(new DiffUtil.ItemCallback<User>() {
            @Override
            public boolean areItemsTheSame(@NonNull User oldItem, @NonNull User newItem) {
                return oldItem.getUid().equals(newItem.getUid());
            }

            @Override
            public boolean areContentsTheSame(@NonNull User oldItem, @NonNull User newItem) {
                return oldItem.getEmail().equals(newItem.getEmail()) &&
                       oldItem.getRole().equals(newItem.getRole()) &&
                       (oldItem.getDisplayName() != null ? oldItem.getDisplayName() : "").equals(newItem.getDisplayName());
            }
        });
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminStudentBinding binding = ItemAdminStudentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StudentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminStudentBinding binding;

        public StudentViewHolder(ItemAdminStudentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(User user) {
            binding.tvStudentName.setText(user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : "Unnamed User");
            binding.tvStudentEmail.setText(user.getEmail());
            
            // Handle role display or other specific logic if needed
            // For now, just basic binding as requested
        }
    }
}
