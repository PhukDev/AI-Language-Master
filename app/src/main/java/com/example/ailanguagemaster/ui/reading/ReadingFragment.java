package com.example.ailanguagemaster.ui.reading;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.databinding.FragmentReadingBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ReadingFragment extends Fragment {
    private FragmentReadingBinding binding;
    private ReadingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReadingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ReadingViewModel.class);

        binding.toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        String exerciseId = getArguments() != null ? getArguments().getString("exerciseId") : null;
        if (exerciseId != null) {
            viewModel.loadExerciseById(exerciseId);
        } else {
            viewModel.loadExercises();
        }

        binding.tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    binding.scrollText.setVisibility(View.VISIBLE);
                    binding.scrollQuestions.setVisibility(View.GONE);
                } else {
                    binding.scrollText.setVisibility(View.GONE);
                    binding.scrollQuestions.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });

        binding.btnSummarize.setOnClickListener(v -> {
            ExerciseEntity current = viewModel.getCurrentExercise().getValue();
            if (current != null) {
                viewModel.summarize(current.getContent());
            }
        });

        binding.btnExplain.setOnClickListener(v -> {
            ExerciseEntity current = viewModel.getCurrentExercise().getValue();
            if (current != null) {
                // For now, explain the first question logic or a general explanation
                viewModel.explainAnswer(current.getContent(), "General Passage Analysis", "Multiple questions");
            }
        });

        binding.btnCloseAi.setOnClickListener(v -> {
            binding.aiAssistantCard.setVisibility(View.GONE);
        });

        viewModel.getAiResponse().observe(getViewLifecycleOwner(), response -> {
            if (response != null) {
                binding.aiAssistantCard.setVisibility(View.VISIBLE);
                binding.aiResponseText.setText(response);
            }
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.loadingProgress.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSummarize.setEnabled(!isLoading);
            binding.btnExplain.setEnabled(!isLoading);
        });

        viewModel.getCurrentExercise().observe(getViewLifecycleOwner(), exercise -> {
            if (exercise != null) {
                binding.readingTitle.setText(exercise.getTitle());
                binding.readingPassage.setText(exercise.getContent());
            }
        });

        viewModel.getQuestions().observe(getViewLifecycleOwner(), this::displayQuestions);
    }

    private void displayQuestions(java.util.List<com.example.ailanguagemaster.data.model.Question> questions) {
        binding.questionsContainer.removeAllViews();
        if (questions == null || questions.isEmpty()) return;

        LayoutInflater inflater = LayoutInflater.from(getContext());
        for (int i = 0; i < questions.size(); i++) {
            com.example.ailanguagemaster.data.model.Question question = questions.get(i);
            View questionView = inflater.inflate(com.example.ailanguagemaster.R.layout.item_reading_question, binding.questionsContainer, false);

            android.widget.TextView tvNumber = questionView.findViewById(com.example.ailanguagemaster.R.id.tv_question_number);
            android.widget.TextView tvText = questionView.findViewById(com.example.ailanguagemaster.R.id.tv_question_text);
            android.widget.RadioGroup rgOptions = questionView.findViewById(com.example.ailanguagemaster.R.id.rg_options);
            android.widget.TextView tvExplanation = questionView.findViewById(com.example.ailanguagemaster.R.id.tv_explanation);
            com.google.android.material.button.MaterialButton btnAiExplain = questionView.findViewById(com.example.ailanguagemaster.R.id.btn_ai_explain);

            tvNumber.setText("QUESTION " + (i + 1) + " OF " + questions.size());
            tvText.setText(question.getText());

            java.util.List<String> options = question.getOptions();
            int[] rbIds = {
                com.example.ailanguagemaster.R.id.rb_option_a,
                com.example.ailanguagemaster.R.id.rb_option_b,
                com.example.ailanguagemaster.R.id.rb_option_c,
                com.example.ailanguagemaster.R.id.rb_option_d
            };

            // Store selected answer for AI explanation
            final String[] selectedAnswer = {""};

            for (int j = 0; j < rbIds.length; j++) {
                android.widget.RadioButton rb = questionView.findViewById(rbIds[j]);
                if (options != null && j < options.size()) {
                    rb.setVisibility(View.VISIBLE);
                    rb.setText(options.get(j));
                    rb.setEnabled(true);
                    rb.setChecked(false);
                    
                    final int optionIndex = j;
                    rb.setOnClickListener(v -> {
                        // Handle answer selection
                        String selectedLetter = String.valueOf((char)('A' + optionIndex));
                        selectedAnswer[0] = options.get(optionIndex);
                        boolean isCorrect = question.getCorrectAnswer().equalsIgnoreCase(selectedLetter);
                        
                        tvExplanation.setVisibility(View.VISIBLE);
                        btnAiExplain.setVisibility(View.VISIBLE);
                        
                        if (isCorrect) {
                            tvExplanation.setText("✓ Correct! The answer is " + question.getCorrectAnswer());
                            tvExplanation.setTextColor(getResources().getColor(com.example.ailanguagemaster.R.color.accent_emerald, null));
                        } else {
                            tvExplanation.setText("✗ Incorrect. The correct answer is " + question.getCorrectAnswer());
                            tvExplanation.setTextColor(getResources().getColor(com.example.ailanguagemaster.R.color.accent_orange, null));
                        }
                        
                        rb.setChecked(true);
                        
                        for (int k = 0; k < rgOptions.getChildCount(); k++) {
                            rgOptions.getChildAt(k).setEnabled(false);
                        }
                    });
                } else {
                    rb.setVisibility(View.GONE);
                }
            }

            // AI Explain button for this specific question
            btnAiExplain.setOnClickListener(v -> {
                com.example.ailanguagemaster.data.local.ExerciseEntity current = viewModel.getCurrentExercise().getValue();
                if (current != null) {
                    viewModel.explainAnswer(current.getContent(), question.getText(), selectedAnswer[0]);
                }
            });

            binding.questionsContainer.addView(questionView);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
