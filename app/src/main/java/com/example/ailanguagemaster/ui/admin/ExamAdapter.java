package com.example.ailanguagemaster.ui.admin;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.databinding.ItemAdminExamBinding;

public class ExamAdapter extends ListAdapter<ExerciseEntity, ExamAdapter.ExamViewHolder> {

    public ExamAdapter() {
        super(new DiffUtil.ItemCallback<ExerciseEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull ExerciseEntity oldItem, @NonNull ExerciseEntity newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull ExerciseEntity oldItem, @NonNull ExerciseEntity newItem) {
                return oldItem.getTitle().equals(newItem.getTitle()) &&
                       oldItem.getType().equals(newItem.getType());
            }
        });
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminExamBinding binding = ItemAdminExamBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExamViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ExamViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminExamBinding binding;

        public ExamViewHolder(ItemAdminExamBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ExerciseEntity exercise) {
            binding.tvExamTitle.setText(exercise.getTitle());
            binding.tvExamMeta.setText("ID: " + exercise.getId());
            
            // Map Type to Skill Chip 1
            binding.chipSkill1.setText(exercise.getType());
            binding.chipSkill2.setVisibility(android.view.View.GONE); // Hide second skill for now
            
            // Default status
            binding.chipStatus.setText("PUBLISHED");
            
            // View count (placeholder as entity doesn't have it yet)
            binding.tvViewCount.setText("0 lượt xem");
        }
    }
}
