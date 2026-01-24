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

    private final OnExamActionListener listener;

    public interface OnExamActionListener {
        void onEdit(ExerciseEntity exercise);
        void onDelete(ExerciseEntity exercise);
    }

    public ExamAdapter(OnExamActionListener listener) {
        super(new DiffUtil.ItemCallback<ExerciseEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull ExerciseEntity oldItem, @NonNull ExerciseEntity newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull ExerciseEntity oldItem, @NonNull ExerciseEntity newItem) {
                return oldItem.getTitle().equals(newItem.getTitle()) &&
                       oldItem.getType().equals(newItem.getType()) &&
                       (oldItem.getContent() != null ? oldItem.getContent() : "").equals(newItem.getContent());
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminExamBinding binding = ItemAdminExamBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExamViewHolder(binding, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ExamViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminExamBinding binding;
        private final OnExamActionListener listener;

        public ExamViewHolder(ItemAdminExamBinding binding, OnExamActionListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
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

            // Click listeners
            binding.btnEdit.setOnClickListener(v -> listener.onEdit(exercise));
            binding.btnDelete.setOnClickListener(v -> listener.onDelete(exercise));
        }
    }
}
