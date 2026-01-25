package com.example.ailanguagemaster.ui.placement;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.databinding.FragmentPlacementTestBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PlacementTestFragment extends Fragment {
    private FragmentPlacementTestBinding binding;
    private PlacementTestViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPlacementTestBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PlacementTestViewModel.class);

        setupObservers();
        setupClickListeners();
    }

    private void setupObservers() {
        viewModel.getCurrentQuestion().observe(getViewLifecycleOwner(), question -> {
            if (question != null) {
                updateUI(question);
            }
        });

        viewModel.getCurrentIndex().observe(getViewLifecycleOwner(), index -> {
            int total = viewModel.getTotalQuestions();
            binding.tvQuestionCount.setText("Question " + (index + 1) + " / " + total);
            binding.progressTest.setProgress((int) (((float) (index + 1) / total) * 100));
            
            binding.btnPrev.setVisibility(index == 0 ? View.GONE : View.VISIBLE);
            binding.btnNext.setText(index == total - 1 ? "Finish" : "Next");
        });

        viewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.btnNext.setEnabled(!isLoading);
            binding.btnPrev.setEnabled(!isLoading);
            if (isLoading) {
                binding.btnNext.setText("Evaluating...");
            }
        });

        viewModel.getTestComplete().observe(getViewLifecycleOwner(), complete -> {
            if (complete != null && complete) {
                showResults();
            }
        });

        viewModel.getTestResult().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                showResultDialog(result);
            }
        });
    }

    private void setupClickListeners() {
        binding.btnNext.setOnClickListener(v -> {
            saveCurrentAnswer();
            
            Integer currentIndex = viewModel.getCurrentIndex().getValue();
            int total = viewModel.getTotalQuestions();
            
            if (currentIndex != null && currentIndex == total - 1) {
                viewModel.finishTest();
            } else {
                viewModel.nextQuestion();
            }
        });

        binding.btnPrev.setOnClickListener(v -> {
            saveCurrentAnswer();
            viewModel.previousQuestion();
        });
    }

    private void updateUI(PlacementTestViewModel.PlacementQuestion question) {
        binding.tvQuestionText.setText(question.getText());
        binding.rgOptions.clearCheck();

        if (question.getType() == PlacementTestViewModel.PlacementQuestion.Type.WRITING) {
            // Show writing input, hide radio options
            binding.rgOptions.setVisibility(View.GONE);
            binding.tilWritingAnswer.setVisibility(View.VISIBLE);
        } else {
            // Show radio options, hide writing input
            binding.rgOptions.setVisibility(View.VISIBLE);
            binding.tilWritingAnswer.setVisibility(View.GONE);

            String[] options = question.getOptions();
            binding.opt1.setText(options.length > 0 ? options[0] : "");
            binding.opt2.setText(options.length > 1 ? options[1] : "");
            binding.opt3.setText(options.length > 2 ? options[2] : "");
            binding.opt4.setText(options.length > 3 ? options[3] : "");

            binding.opt1.setVisibility(options.length > 0 ? View.VISIBLE : View.GONE);
            binding.opt2.setVisibility(options.length > 1 ? View.VISIBLE : View.GONE);
            binding.opt3.setVisibility(options.length > 2 ? View.VISIBLE : View.GONE);
            binding.opt4.setVisibility(options.length > 3 ? View.VISIBLE : View.GONE);
        }
    }

    private void saveCurrentAnswer() {
        PlacementTestViewModel.PlacementQuestion question = viewModel.getCurrentQuestion().getValue();
        if (question == null) return;

        if (question.getType() == PlacementTestViewModel.PlacementQuestion.Type.WRITING) {
            String writingText = binding.etWritingAnswer.getText().toString();
            viewModel.setWritingAnswer(writingText);
        } else {
            int selectedId = binding.rgOptions.getCheckedRadioButtonId();
            int answerIndex = -1;
            
            if (selectedId == R.id.opt_1) answerIndex = 0;
            else if (selectedId == R.id.opt_2) answerIndex = 1;
            else if (selectedId == R.id.opt_3) answerIndex = 2;
            else if (selectedId == R.id.opt_4) answerIndex = 3;
            
            if (answerIndex >= 0) {
                viewModel.selectAnswer(answerIndex);
            }
        }
    }

    private void showResults() {
        // Results are shown via the result observer
    }

    private void showResultDialog(PlacementTestViewModel.TestResult result) {
        String message = String.format(
                "📖 Reading: %.0f%%\n" +
                "✍️ Writing: %.0f%%\n" +
                "📊 Tổng điểm: %.0f%%\n\n" +
                "🎯 Trình độ: %s\n\n" +
                "Lộ trình học tập đã được cá nhân hóa cho bạn!",
                result.readingScore, result.writingScore, result.overallScore, result.level
        );

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext(), R.style.CustomAlertDialog)
                .setTitle("🎉 Hoàn thành bài đánh giá!")
                .setMessage(message)
                .setPositiveButton("Bắt đầu học", (dialog, which) -> {
                    Navigation.findNavController(requireView())
                            .navigate(R.id.action_placementTestFragment_to_dashboardFragment);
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
