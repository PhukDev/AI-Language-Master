package com.example.ailanguagemaster.ui.writing;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ailanguagemaster.databinding.FragmentWritingBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class WritingFragment extends Fragment {
    private FragmentWritingBinding binding;
    private WritingViewModel viewModel;

    private final ActivityResultLauncher<String> getContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    viewModel.performOCR(uri);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWritingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(WritingViewModel.class);

        if (getArguments() != null) {
            String exerciseId = getArguments().getString("exerciseId");
            if (exerciseId != null) {
                viewModel.loadExerciseById(exerciseId);
            }
        }

        binding.toolbar.setNavigationOnClickListener(v -> androidx.navigation.Navigation.findNavController(v).popBackStack());

        binding.btnOcr.setOnClickListener(v -> getContent.launch("image/*"));

        binding.btnSubmitPro.setOnClickListener(v -> {
            String content = binding.writingInput.getText().toString();
            viewModel.submitWriting(content);
        });

        binding.btnCloseFeedback.setOnClickListener(v -> {
            binding.cardFeedback.setVisibility(View.GONE);
        });

        viewModel.getWritingContent().observe(getViewLifecycleOwner(), content -> {
            if (!binding.writingInput.getText().toString().equals(content)) {
                binding.writingInput.setText(content);
            }
        });

        viewModel.getFeedback().observe(getViewLifecycleOwner(), feedback -> {
            if (feedback != null && !feedback.isEmpty()) {
                binding.cardFeedback.setVisibility(android.view.View.VISIBLE);
                binding.tvDetailedFeedback.setText(feedback);
                
                android.widget.Toast.makeText(getContext(), "Evaluation Complete", android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getVocabularySuggestions().observe(getViewLifecycleOwner(), suggestions -> {
            if (suggestions != null && !suggestions.isEmpty()) {
                binding.tvVocabHeader.setVisibility(android.view.View.VISIBLE);
                binding.cgVocabSuggestions.setVisibility(android.view.View.VISIBLE);
                binding.cgVocabSuggestions.removeAllViews();
                
                for (String suggestion : suggestions) {
                    com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(getContext());
                    chip.setText(suggestion);
                    chip.setChipBackgroundColorResource(com.example.ailanguagemaster.R.color.surface_dark);
                    chip.setTextColor(getResources().getColor(com.example.ailanguagemaster.R.color.text_primary, null));
                    chip.setChipStrokeColorResource(com.example.ailanguagemaster.R.color.slate_800);
                    chip.setChipStrokeWidth(1f);
                    binding.cgVocabSuggestions.addView(chip);
                }
            } else {
                binding.tvVocabHeader.setVisibility(android.view.View.GONE);
                binding.cgVocabSuggestions.setVisibility(android.view.View.GONE);
            }
        });

        viewModel.getScoreTask().observe(getViewLifecycleOwner(), score -> {
            binding.tvScoreTask.setText(String.format("%.1f", score));
            binding.pbScoreTask.setProgress((int) (score * 10));
        });

        viewModel.getScoreCoherence().observe(getViewLifecycleOwner(), score -> {
            binding.tvScoreCoherence.setText(String.format("%.1f", score));
            binding.pbScoreCoherence.setProgress((int) (score * 10));
        });

        viewModel.getScoreLexical().observe(getViewLifecycleOwner(), score -> {
            binding.tvScoreVocab.setText(String.format("%.1f", score));
            binding.pbScoreVocab.setProgress((int) (score * 10));
        });

        viewModel.getScoreGrammar().observe(getViewLifecycleOwner(), score -> {
            binding.tvScoreGrammar.setText(String.format("%.1f", score));
            binding.pbScoreGrammar.setProgress((int) (score * 10));
        });

        viewModel.getOverallBand().observe(getViewLifecycleOwner(), score -> {
            binding.toolbar.setTitle("Writing Band: " + String.format("%.1f", score));
        });

        viewModel.getCurrentExercise().observe(getViewLifecycleOwner(), exercise -> {
            if (exercise != null) {
                binding.exerciseTitle.setText(exercise.getContent());
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
            // Note: I removed the loading spinner from the new layout for now, 
            // but I'll add it back or use a different indicator if needed.
            // binding.loadingProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSubmitPro.setEnabled(!isLoading);
            binding.btnOcr.setEnabled(!isLoading);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
