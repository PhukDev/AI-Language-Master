package com.example.ailanguagemaster.ui.reading;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.ailanguagemaster.data.local.ExerciseEntity;
import com.example.ailanguagemaster.data.model.Mastery;
import com.example.ailanguagemaster.data.repository.AuthRepository;
import com.example.ailanguagemaster.data.repository.ExerciseRepository;
import com.example.ailanguagemaster.data.repository.MasteryRepository;
import com.example.ailanguagemaster.data.repository.UserStatsRepository;
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.domain.usecase.ReadingAssistantUseCase;
import com.example.ailanguagemaster.domain.usecase.UpdateMasteryUseCase;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.gson.Gson;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class ReadingViewModel extends ViewModel {
    private final ReadingAssistantUseCase readingAssistantUseCase;
    private final ExerciseRepository exerciseRepository;
    private final UserStatsRepository userStatsRepository;
    private final AuthRepository authRepository;
    private final MasteryRepository masteryRepository;
    private final UpdateMasteryUseCase updateMasteryUseCase;
    private final Executor executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<ExerciseEntity>> _exercises = new MutableLiveData<>();
    public LiveData<List<ExerciseEntity>> getExercises() { return _exercises; }

    private final MutableLiveData<ExerciseEntity> _currentExercise = new MutableLiveData<>();
    public LiveData<ExerciseEntity> getCurrentExercise() { return _currentExercise; }

    private final MutableLiveData<List<com.example.ailanguagemaster.data.model.Question>> _questions = new MutableLiveData<>();
    public LiveData<List<com.example.ailanguagemaster.data.model.Question>> getQuestions() { return _questions; }

    private final MutableLiveData<String> _aiResponse = new MutableLiveData<>();
    public LiveData<String> getAiResponse() { return _aiResponse; }

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> isLoading() { return _isLoading; }

    private final Gson gson = new Gson();

    @Inject
    public ReadingViewModel(ReadingAssistantUseCase readingAssistantUseCase, 
                          ExerciseRepository exerciseRepository,
                          UserStatsRepository userStatsRepository,
                          AuthRepository authRepository,
                          MasteryRepository masteryRepository,
                          UpdateMasteryUseCase updateMasteryUseCase) {
        this.readingAssistantUseCase = readingAssistantUseCase;
        this.exerciseRepository = exerciseRepository;
        this.userStatsRepository = userStatsRepository;
        this.authRepository = authRepository;
        this.masteryRepository = masteryRepository;
        this.updateMasteryUseCase = updateMasteryUseCase;
        loadExercises();
    }

    public void loadExercises() {
        executor.execute(() -> {
            List<ExerciseEntity> list = exerciseRepository.getExercisesByTypeLocal("READING");
            _exercises.postValue(list);
        });
    }

    public void loadExerciseById(String id) {
        executor.execute(() -> {
            ExerciseEntity exercise = exerciseRepository.getExerciseById(id);
            if (exercise != null) {
                selectExercise(exercise);
            }
        });
    }

    public void selectExercise(ExerciseEntity exercise) {
        _currentExercise.postValue(exercise);
        if (exercise.getQuestionsJson() != null) {
            java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<com.example.ailanguagemaster.data.model.Question>>() {}.getType();
            List<com.example.ailanguagemaster.data.model.Question> questions = gson.fromJson(exercise.getQuestionsJson(), listType);
            _questions.postValue(questions);
        }
    }

    public void summarize(String content) {
        _isLoading.setValue(true);
        ListenableFuture<GenerateContentResponse> future = readingAssistantUseCase.summarize(content);
        
        Futures.addCallback(future, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                _aiResponse.postValue(result.getText());
                _isLoading.postValue(false);
            }

            @Override
            public void onFailure(Throwable t) {
                _aiResponse.postValue("Error: " + t.getMessage());
                _isLoading.postValue(false);
            }
        }, executor);
    }

    public void explainAnswer(String content, String question, String answer) {
        _isLoading.setValue(true);
        ListenableFuture<GenerateContentResponse> future = readingAssistantUseCase.explainAnswer(content, question, answer);

        Futures.addCallback(future, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                _aiResponse.postValue(result.getText());
                _isLoading.postValue(false);
            }

            @Override
            public void onFailure(Throwable t) {
                _aiResponse.postValue("Error: " + t.getMessage());
                _isLoading.postValue(false);
            }
        }, executor);
    }

    public void completeExercise(double scorePercent) {
        String userId = authRepository.getCurrentUser() != null ? authRepository.getCurrentUser().getUid() : "guest";
        
        // Update user stats
        userStatsRepository.getUserStats(userId, stats -> {
            stats.setTotalExercises(stats.getTotalExercises() + 1);
            stats.setCompletedToday(stats.getCompletedToday() + 1);
            
            // Average accuracy
            double currentTotalAccuracy = stats.getAccuracy() * (stats.getTotalExercises() - 1);
            double newAccuracy = (currentTotalAccuracy + scorePercent) / stats.getTotalExercises();
            stats.setAccuracy((int) newAccuracy);
            
            stats.setLastActiveTimestamp(System.currentTimeMillis());
            userStatsRepository.updateStats(stats);
        });
        
        // Update BKT mastery for reading skill
        if (!userId.equals("guest")) {
            boolean isCorrect = scorePercent >= 70.0; // Consider 70%+ as "correct"
            updateReadingMastery(userId, isCorrect);
        }
    }
    
    private void updateReadingMastery(String userId, boolean isCorrect) {
        masteryRepository.getMasteryByUserId(userId)
            .addOnSuccessListener(querySnapshot -> {
                Mastery readingMastery = null;
                for (Mastery m : querySnapshot.toObjects(Mastery.class)) {
                    if ("reading".equals(m.getSkillTagId()) || "READING".equals(m.getSkillTagId())) {
                        readingMastery = m;
                        break;
                    }
                }
                
                if (readingMastery == null) {
                    // Initialize if not exists
                    readingMastery = new Mastery(userId, "reading", 0.3, com.google.firebase.Timestamp.now());
                }
                
                updateMasteryUseCase.execute(readingMastery, isCorrect);
            });
    }
}
