package com.example.ailanguagemaster.ui.writing;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.databinding.ItemTopicBinding;

public class WritingTopicAdapter extends ListAdapter<ExerciseEntity, WritingTopicAdapter.ViewHolder> {
    private final OnTopicClickListener listener;

    public interface OnTopicClickListener {
        void onTopicClick(ExerciseEntity exercise);
    }

    public WritingTopicAdapter(OnTopicClickListener listener) {
        super(new DiffUtil.ItemCallback<ExerciseEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull ExerciseEntity oldItem, @NonNull ExerciseEntity newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull ExerciseEntity oldItem, @NonNull ExerciseEntity newItem) {
                return oldItem.getTitle().equals(newItem.getTitle()) &&
                       oldItem.getContent().equals(newItem.getContent());
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTopicBinding binding = ItemTopicBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemTopicBinding binding;

        ViewHolder(ItemTopicBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ExerciseEntity exercise, OnTopicClickListener listener) {
            binding.tvTopicTitle.setText(exercise.getTitle());
            binding.tvTopicType.setText("IELTS Writing Task 2");
            binding.getRoot().setOnClickListener(v -> listener.onTopicClick(exercise));
        }
    }
}
