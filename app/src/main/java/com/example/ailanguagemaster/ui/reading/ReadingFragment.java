package com.example.ailanguagemaster.ui.reading;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.model.Question;
import com.example.ailanguagemaster.databinding.FragmentReadingBinding;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ReadingFragment extends Fragment {
    private FragmentReadingBinding binding;
    private ReadingViewModel viewModel;
    
    // Track user answers: questionIndex -> answer (letter for MC, text for fill-in)
    private final Map<Integer, String> userAnswers = new HashMap<>();
    private List<Question> currentQuestions;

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
                viewModel.explainAnswer(current.getContent(), "General Passage Analysis", "Multiple questions");
            }
        });
        
        // Submit button click handler
        binding.btnSubmit.setOnClickListener(v -> submitAnswers());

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

        viewModel.getQuestions().observe(getViewLifecycleOwner(), questions -> {
            currentQuestions = questions;
            userAnswers.clear();
            displayQuestions(questions);
        });
    }

    /**
     * Check if a question requires multiple answers (e.g., "B,E" or "C,D,E")
     */
    private boolean isMultiAnswerQuestion(Question question) {
        String correctAnswer = question.getCorrectAnswer();
        return correctAnswer != null && correctAnswer.contains(",");
    }

    /**
     * Check if a question is fill-in-blank type
     */
    private boolean isFillInBlankQuestion(Question question) {
        Question.Type type = question.getType();
        if (type == Question.Type.FILL_IN_BLANK) {
            return true;
        }
        // Also check if options list is empty (another indicator of fill-in-blank)
        List<String> options = question.getOptions();
        return options == null || options.isEmpty();
    }

    private void displayQuestions(List<Question> questions) {
        binding.questionsContainer.removeAllViews();
        if (questions == null || questions.isEmpty()) {
            binding.btnSubmit.setVisibility(View.GONE);
            return;
        }
        
        binding.btnSubmit.setVisibility(View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(getContext());
        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);
            View questionView = inflater.inflate(R.layout.item_reading_question, binding.questionsContainer, false);

            TextView tvNumber = questionView.findViewById(R.id.tv_question_number);
            TextView tvText = questionView.findViewById(R.id.tv_question_text);
            RadioGroup rgOptions = questionView.findViewById(R.id.rg_options);
            TextInputLayout tilFillBlank = questionView.findViewById(R.id.til_fill_blank);
            EditText etFillBlank = questionView.findViewById(R.id.et_fill_blank);
            TextView tvMultiWarning = questionView.findViewById(R.id.tv_multi_answer_warning);
            TextView tvExplanation = questionView.findViewById(R.id.tv_explanation);
            MaterialButton btnAiExplain = questionView.findViewById(R.id.btn_ai_explain);

            tvNumber.setText("CÂU HỎI " + (i + 1) + " / " + questions.size());
            tvText.setText(question.getText());

            final int questionIndex = i;
            
            // Check question type
            if (isFillInBlankQuestion(question)) {
                // FILL_IN_BLANK question
                rgOptions.setVisibility(View.GONE);
                tilFillBlank.setVisibility(View.VISIBLE);
                
                etFillBlank.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        String answer = s.toString().trim();
                        if (!answer.isEmpty()) {
                            userAnswers.put(questionIndex, answer);
                        } else {
                            userAnswers.remove(questionIndex);
                        }
                    }
                });
                
            } else if (isMultiAnswerQuestion(question)) {
                // Multi-answer question - show warning but still allow interaction
                rgOptions.setVisibility(View.VISIBLE);
                tilFillBlank.setVisibility(View.GONE);
                tvMultiWarning.setVisibility(View.VISIBLE);
                
                // Setup options but mark as answered when any option is selected
                setupRadioOptions(questionView, question, questionIndex, tvExplanation, btnAiExplain);
                
            } else {
                // Standard MULTIPLE_CHOICE question
                rgOptions.setVisibility(View.VISIBLE);
                tilFillBlank.setVisibility(View.GONE);
                
                setupRadioOptions(questionView, question, questionIndex, tvExplanation, btnAiExplain);
            }

            btnAiExplain.setOnClickListener(v -> {
                ExerciseEntity current = viewModel.getCurrentExercise().getValue();
                if (current != null) {
                    String userAnswer = userAnswers.get(questionIndex);
                    viewModel.explainAnswer(current.getContent(), question.getText(), 
                        userAnswer != null ? userAnswer : "No answer selected");
                }
            });

            binding.questionsContainer.addView(questionView);
        }
    }
    
    private void setupRadioOptions(View questionView, Question question, int questionIndex, 
                                   TextView tvExplanation, MaterialButton btnAiExplain) {
        List<String> options = question.getOptions();
        int[] rbIds = {
            R.id.rb_option_a,
            R.id.rb_option_b,
            R.id.rb_option_c,
            R.id.rb_option_d,
            R.id.rb_option_e,
            R.id.rb_option_f,
            R.id.rb_option_g,
            R.id.rb_option_h,
            R.id.rb_option_i,
            R.id.rb_option_j
        };
        RadioGroup rgOptions = questionView.findViewById(R.id.rg_options);

        for (int j = 0; j < rbIds.length; j++) {
            RadioButton rb = questionView.findViewById(rbIds[j]);
            if (options != null && j < options.size()) {
                rb.setVisibility(View.VISIBLE);
                rb.setText(options.get(j));
                rb.setEnabled(true);
                rb.setChecked(false);
                
                final int optionIndex = j;
                rb.setOnClickListener(v -> {
                    String selectedLetter = String.valueOf((char)('A' + optionIndex));
                    
                    // Store answer for scoring
                    userAnswers.put(questionIndex, selectedLetter);
                    
                    // Check if correct 
                    boolean isCorrect = checkAnswer(question.getCorrectAnswer(), selectedLetter);
                    
                    tvExplanation.setVisibility(View.VISIBLE);
                    btnAiExplain.setVisibility(View.VISIBLE);
                    
                    if (isCorrect) {
                        tvExplanation.setText("✓ Chính xác! Đáp án đúng là " + question.getCorrectAnswer());
                        tvExplanation.setTextColor(getResources().getColor(R.color.accent_emerald, null));
                    } else {
                        tvExplanation.setText("✗ Sai. Đáp án đúng là " + question.getCorrectAnswer());
                        tvExplanation.setTextColor(getResources().getColor(R.color.accent_orange, null));
                    }
                    
                    rb.setChecked(true);
                    
                    // Disable other options after selection
                    for (int k = 0; k < rgOptions.getChildCount(); k++) {
                        rgOptions.getChildAt(k).setEnabled(false);
                    }
                });
            } else {
                rb.setVisibility(View.GONE);
            }
        }
    }
    
    /**
     * Check if user's answer matches the correct answer.
     * Handles both single answers ("A") and multi-answers ("B,E").
     * For multi-answer questions, a single selection is considered correct if it's one of the options.
     */
    private boolean checkAnswer(String correctAnswer, String userAnswer) {
        if (correctAnswer == null || userAnswer == null) {
            return false;
        }
        
        // Normalize both answers
        String normalizedCorrect = correctAnswer.trim().toUpperCase();
        String normalizedUser = userAnswer.trim().toUpperCase();
        
        // Check for exact match first
        if (normalizedCorrect.equalsIgnoreCase(normalizedUser)) {
            return true;
        }
        
        // For multi-answer questions (e.g., "B,E"), check if user selected one of them
        // This is partial credit - we'll mark it as "partially correct"
        if (normalizedCorrect.contains(",")) {
            String[] correctOptions = normalizedCorrect.split(",");
            for (String option : correctOptions) {
                if (option.trim().equalsIgnoreCase(normalizedUser)) {
                    return true; // User selected one of the correct options
                }
            }
        }
        
        // For fill-in-blank, do case-insensitive comparison
        return normalizedCorrect.equalsIgnoreCase(normalizedUser);
    }
    
    private void submitAnswers() {
        if (currentQuestions == null || currentQuestions.isEmpty()) {
            Toast.makeText(getContext(), "Không có câu hỏi nào!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        int totalQuestions = currentQuestions.size();
        int answeredQuestions = userAnswers.size();
        
        // Check if all questions are answered
        if (answeredQuestions < totalQuestions) {
            Toast.makeText(getContext(), 
                "Vui lòng trả lời tất cả " + totalQuestions + " câu hỏi! (Đã trả lời: " + answeredQuestions + ")", 
                Toast.LENGTH_LONG).show();
            return;
        }
        
        // Calculate score
        int correctCount = 0;
        for (int i = 0; i < totalQuestions; i++) {
            String userAnswer = userAnswers.get(i);
            String correctAnswer = currentQuestions.get(i).getCorrectAnswer();
            if (checkAnswer(correctAnswer, userAnswer)) {
                correctCount++;
            }
        }
        
        double scorePercent = (correctCount * 100.0) / totalQuestions;
        
        // Update BKT and stats via ViewModel
        viewModel.completeExercise(scorePercent);
        
        // Show result dialog
        showResultDialog(correctCount, totalQuestions, scorePercent);
    }
    
    private void showResultDialog(int correct, int total, double percent) {
        String emoji = percent >= 70 ? "🎉" : percent >= 50 ? "👍" : "💪";
        String message = percent >= 70 ? "Tuyệt vời! Bạn đã làm rất tốt!" : 
                         percent >= 50 ? "Khá tốt! Hãy tiếp tục luyện tập!" : 
                         "Đừng nản lòng! Hãy thử lại nhé!";
        
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
            .setTitle(emoji + " Kết quả bài làm")
            .setMessage(
                "Số câu đúng: " + correct + "/" + total + "\n" +
                "Điểm: " + String.format("%.1f", percent) + "%\n\n" + 
                message
            )
            .setPositiveButton("Tiếp tục", (dialog, which) -> {
                Navigation.findNavController(requireView()).popBackStack();
            })
            .setNegativeButton("Xem lại bài", (dialog, which) -> {
                dialog.dismiss();
            })
            .setCancelable(false)
            .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
