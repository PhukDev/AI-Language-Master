package com.example.ailanguagemaster.ui.placement;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.databinding.FragmentPlacementTestBinding;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PlacementTestFragment extends Fragment {
    private FragmentPlacementTestBinding binding;
    private int currentQuestionIndex = 0;
    private List<PlacementQuestion> questions;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPlacementTestBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupQuestions();
        updateUI();

        binding.btnNext.setOnClickListener(v -> {
            if (currentQuestionIndex < questions.size() - 1) {
                currentQuestionIndex++;
                updateUI();
            } else {
                finishTest();
            }
        });

        binding.btnPrev.setOnClickListener(v -> {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                updateUI();
            }
        });
    }

    private void setupQuestions() {
        questions = new ArrayList<>();
        questions.add(new PlacementQuestion("Kỹ năng nào bạn muốn cải thiện nhất?", new String[]{"Listening", "Speaking", "Reading", "Writing"}));
        questions.add(new PlacementQuestion("Bạn đã từng thi IELTS/TOEIC chưa?", new String[]{"Chưa từng", "Đã thi (dưới 5.0/500)", "Đã thi (5.0-6.5/500-800)", "Đã thi (trên 6.5/800)"}));
        questions.add(new PlacementQuestion("Mục tiêu điểm số của bạn là bao nhiêu?", new String[]{"Cơ bản", "Trung cấp", "Cao cấp", "Chuyên gia"}));
    }

    private void updateUI() {
        PlacementQuestion q = questions.get(currentQuestionIndex);
        binding.tvQuestionCount.setText("Câu hỏi " + (currentQuestionIndex + 1) + " / " + questions.size());
        binding.tvQuestionText.setText(q.getText());
        binding.progressTest.setProgress((int) (((float) (currentQuestionIndex + 1) / questions.size()) * 100));

        binding.opt1.setText(q.getOptions()[0]);
        binding.opt2.setText(q.getOptions()[1]);
        binding.opt3.setText(q.getOptions()[2]);
        binding.opt4.setText(q.getOptions()[3]);

        binding.rgOptions.clearCheck();
        
        binding.btnPrev.setVisibility(currentQuestionIndex == 0 ? View.GONE : View.VISIBLE);
        binding.btnNext.setText(currentQuestionIndex == questions.size() - 1 ? "Hoàn thành" : "Tiếp theo");
    }

    private void finishTest() {
        Toast.makeText(getContext(), "Cảm ơn bạn đã hoàn thành bài đánh giá!", Toast.LENGTH_SHORT).show();
        Navigation.findNavController(requireView()).navigate(R.id.action_placementTestFragment_to_dashboardFragment);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private static class PlacementQuestion {
        private String text;
        private String[] options;

        public PlacementQuestion(String text, String[] options) {
            this.text = text;
            this.options = options;
        }

        public String getText() { return text; }
        public String[] getOptions() { return options; }
    }
}
