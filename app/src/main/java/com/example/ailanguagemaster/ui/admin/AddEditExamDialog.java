package com.example.ailanguagemaster.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.ailanguagemaster.R;
import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.model.Exercise;
import com.example.ailanguagemaster.databinding.DialogAddEditExamBinding;

import java.util.UUID;

public class AddEditExamDialog extends DialogFragment {

    private DialogAddEditExamBinding binding;
    private ExerciseEntity exercise;
    private OnSaveListener listener;

    public interface OnSaveListener {
        void onSave(ExerciseEntity exercise, boolean isNew);
    }

    public static AddEditExamDialog newInstance(@Nullable ExerciseEntity exercise) {
        AddEditExamDialog fragment = new AddEditExamDialog();
        fragment.exercise = exercise;
        return fragment;
    }

    public void setOnSaveListener(OnSaveListener listener) {
        this.listener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.Theme_AILanguageMaster_FullScreenDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogAddEditExamBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupToolbar();
        setupSpinner();
        if (exercise != null) {
            populateData();
        }
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> dismiss());
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_save) {
                saveExercise();
                return true;
            }
            return false;
        });
    }

    private void setupSpinner() {
        String[] types = {Exercise.Type.READING.name(), Exercise.Type.WRITING.name()};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, types);
        binding.spinnerType.setAdapter(adapter);
    }

    private void populateData() {
        binding.toolbar.setTitle("Sửa đề thi");
        binding.etTitle.setText(exercise.getTitle());
        binding.etContent.setText(exercise.getContent());
        binding.spinnerType.setText(exercise.getType(), false);
        binding.etSkillTags.setText(exercise.getSkillTagIds());
        binding.etQuestions.setText(exercise.getQuestionsJson());
    }

    private void saveExercise() {
        String title = binding.etTitle.getText().toString().trim();
        String content = binding.etContent.getText().toString().trim();
        String type = binding.spinnerType.getText().toString();
        String skillTags = binding.etSkillTags.getText().toString().trim();
        String questions = binding.etQuestions.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etTitle.setError("Bắt buộc");
            return;
        }

        boolean isNew = (exercise == null);
        if (isNew) {
            exercise = new ExerciseEntity();
            exercise.setId(UUID.randomUUID().toString());
        }

        exercise.setTitle(title);
        exercise.setContent(content);
        exercise.setType(type);
        exercise.setSkillTagIds(skillTags);
        exercise.setQuestionsJson(questions);

        if (listener != null) {
            listener.onSave(exercise, isNew);
        }
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
