package com.example.ailanguagemaster.ui.writing;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.data.repository.AuthRepository;
import com.example.ailanguagemaster.data.repository.ExerciseRepository;
import com.example.ailanguagemaster.data.repository.MasteryRepository;
import com.example.ailanguagemaster.data.repository.UserStatsRepository;
import com.example.ailanguagemaster.domain.usecase.EvaluateWritingUseCase;
import com.example.ailanguagemaster.domain.usecase.OCRUseCase;
import com.example.ailanguagemaster.domain.usecase.UpdateMasteryUseCase;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import org.json.JSONArray;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class WritingViewModel extends ViewModel {
    private final OCRUseCase ocrUseCase;
    private final EvaluateWritingUseCase evaluateWritingUseCase;
    private final UpdateMasteryUseCase updateMasteryUseCase;
    private final MasteryRepository masteryRepository;
    private final UserStatsRepository userStatsRepository;
    private final AuthRepository authRepository;
    private final ExerciseRepository exerciseRepository;
    private final Executor executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<String> _writingContent = new MutableLiveData<>("");
    public LiveData<String> getWritingContent() { return _writingContent; }

    private final MutableLiveData<String> _feedback = new MutableLiveData<>();
    public LiveData<String> getFeedback() { return _feedback; }

    // Scores
    private final MutableLiveData<Double> _scoreTask = new MutableLiveData<>(0.0);
    public LiveData<Double> getScoreTask() { return _scoreTask; }

    private final MutableLiveData<Double> _scoreCoherence = new MutableLiveData<>(0.0);
    public LiveData<Double> getScoreCoherence() { return _scoreCoherence; }

    private final MutableLiveData<Double> _scoreLexical = new MutableLiveData<>(0.0);
    public LiveData<Double> getScoreLexical() { return _scoreLexical; }

    private final MutableLiveData<Double> _scoreGrammar = new MutableLiveData<>(0.0);
    public LiveData<Double> getScoreGrammar() { return _scoreGrammar; }

    private final MutableLiveData<Double> _overallBand = new MutableLiveData<>(0.0);
    public LiveData<Double> getOverallBand() { return _overallBand; }

    private final MutableLiveData<List<String>> _vocabularySuggestions = new MutableLiveData<>();
    public LiveData<List<String>> getVocabularySuggestions() { return _vocabularySuggestions; }

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> isLoading() { return _isLoading; }

    private final MutableLiveData<List<ExerciseEntity>> _exercises = new MutableLiveData<>();
    public LiveData<List<ExerciseEntity>> getExercises() { return _exercises; }

    private final MutableLiveData<ExerciseEntity> _currentExercise = new MutableLiveData<>();
    public LiveData<ExerciseEntity> getCurrentExercise() { return _currentExercise; }

    @Inject
    public WritingViewModel(
            OCRUseCase ocrUseCase,
            EvaluateWritingUseCase evaluateWritingUseCase,
            UpdateMasteryUseCase updateMasteryUseCase,
            MasteryRepository masteryRepository,
            UserStatsRepository userStatsRepository,
            AuthRepository authRepository,
            ExerciseRepository exerciseRepository) {
        this.ocrUseCase = ocrUseCase;
        this.evaluateWritingUseCase = evaluateWritingUseCase;
        this.updateMasteryUseCase = updateMasteryUseCase;
        this.masteryRepository = masteryRepository;
        this.userStatsRepository = userStatsRepository;
        this.authRepository = authRepository;
        this.exerciseRepository = exerciseRepository;
        loadExercises();
    }

    public void loadExercises() {
        executor.execute(() -> {
            List<ExerciseEntity> list = exerciseRepository.getExercisesByTypeLocal("WRITING");
            _exercises.postValue(list);
            if (!list.isEmpty()) {
                _currentExercise.postValue(list.get(0));
            }
        });
    }

    public void loadExerciseById(String id) {
        executor.execute(() -> {
            ExerciseEntity exercise = exerciseRepository.getExerciseById(id);
            if (exercise != null) {
                _currentExercise.postValue(exercise);
            }
        });
    }

    public void setWritingContent(String content) {
        _writingContent.setValue(content);
    }

    public void performOCR(Uri uri) {
        _isLoading.setValue(true);
        try {
            ocrUseCase.execute(uri).addOnSuccessListener(text -> {
                _writingContent.setValue(text.getText());
                _isLoading.setValue(false);
            }).addOnFailureListener(e -> {
                _feedback.setValue("OCR Error: " + e.getMessage());
                _isLoading.setValue(false);
            });
        } catch (IOException e) {
            _feedback.setValue("File Error: " + e.getMessage());
            _isLoading.setValue(false);
        }
    }

    public void submitWriting(String content) {
        if (content == null || content.trim().isEmpty()) {
            _feedback.setValue("Vui lòng nhập nội dung bài viết.");
            return;
        }

        _isLoading.setValue(true);
        String title = _currentExercise.getValue() != null ? _currentExercise.getValue().getTitle() : "IELTS Writing Task 2";
        String context = _currentExercise.getValue() != null ? _currentExercise.getValue().getContent() : "IELTS Writing";

        ListenableFuture<GenerateContentResponse> future = evaluateWritingUseCase.execute(title, context, content);
        
        Futures.addCallback(future, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                try {
                    String cleanJson = result.getText().replace("```json", "").replace("```", "").trim();
                    org.json.JSONObject json = new org.json.JSONObject(cleanJson);
                    
                    _scoreTask.postValue(json.getDouble("taskResponse"));
                    _scoreCoherence.postValue(json.getDouble("coherenceCohesion"));
                    _scoreLexical.postValue(json.getDouble("lexicalResource"));
                    _scoreGrammar.postValue(json.getDouble("grammarRangeAccuracy"));
                    _overallBand.postValue(json.getDouble("overallBand"));
                    _feedback.postValue(json.getString("detailedFeedback"));

                    if (json.has("vocabularySuggestions")) {
                        JSONArray suggestionsArray = json.getJSONArray("vocabularySuggestions");
                        List<String> suggestions = new ArrayList<>();
                        for (int i = 0; i < suggestionsArray.length(); i++) {
                            suggestions.add(suggestionsArray.getString(i));
                        }
                        _vocabularySuggestions.postValue(suggestions);
                    }

                    updateMastery(json.getDouble("overallBand"));
                    updateUserStats(json.getDouble("overallBand"));
                } catch (Exception e) {
                    _feedback.postValue("Parsing Error: " + e.getMessage() + "\nRaw: " + result.getText());
                }
                _isLoading.postValue(false);
            }

            @Override
            public void onFailure(Throwable t) {
                _feedback.postValue("AI Error: " + t.getMessage());
                _isLoading.postValue(false);
            }
        }, executor);
    }

    private void updateMastery(double score) {
        if (authRepository.getCurrentUser() == null) return;
        
        String userId = authRepository.getCurrentUser().getUid();
        masteryRepository.getMasteryByUserId(userId).addOnSuccessListener(queryDocumentSnapshots -> {
            // Find Writing mastery or create new
            com.example.ailanguagemaster.data.model.Mastery writingMastery = null;
            for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                com.example.ailanguagemaster.data.model.Mastery m = doc.toObject(com.example.ailanguagemaster.data.model.Mastery.class);
                if (m != null && m.getSkillTagId().equals("writing")) {
                    writingMastery = m;
                    break;
                }
            }
            
            if (writingMastery == null) {
                writingMastery = new com.example.ailanguagemaster.data.model.Mastery(userId, "writing", 0.1, com.google.firebase.Timestamp.now());
            }
            
            // Assume score > 6.0 is "success" for BKT probability update
            updateMasteryUseCase.execute(writingMastery, score >= 6.0);
        });
    }

    private void updateUserStats(double score) {
        String userId = authRepository.getCurrentUser() != null ? authRepository.getCurrentUser().getUid() : "guest";
        userStatsRepository.getUserStats(userId, stats -> {
            stats.setTotalExercises(stats.getTotalExercises() + 1);
            stats.setCompletedToday(stats.getCompletedToday() + 1);
            
            // Calculate new average accuracy
            double currentTotalAccuracy = stats.getAccuracy() * (stats.getTotalExercises() - 1);
            double newAccuracy = (currentTotalAccuracy + (score / 9.0 * 100)) / stats.getTotalExercises();
            stats.setAccuracy((int) newAccuracy);
            
            stats.setLastActiveTimestamp(System.currentTimeMillis());
            userStatsRepository.updateStats(stats);
        });
    }
}
