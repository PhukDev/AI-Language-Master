package com.example.ailanguagemaster.ui.placement;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ailanguagemaster.data.model.Mastery;
import com.example.ailanguagemaster.data.model.UserStats;
import com.example.ailanguagemaster.data.repository.AuthRepository;
import com.example.ailanguagemaster.data.repository.MasteryRepository;
import com.example.ailanguagemaster.data.repository.UserRepository;
import com.example.ailanguagemaster.data.repository.UserStatsRepository;
import com.example.ailanguagemaster.domain.usecase.EvaluateWritingUseCase;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.firebase.Timestamp;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class PlacementTestViewModel extends ViewModel {
    private final EvaluateWritingUseCase evaluateWritingUseCase;
    private final MasteryRepository masteryRepository;
    private final UserStatsRepository userStatsRepository;
    private final AuthRepository authRepository;
    private final UserRepository userRepository;
    private final Executor executor = Executors.newSingleThreadExecutor();

    private final List<PlacementQuestion> questions = new ArrayList<>();
    private final List<Integer> userAnswers = new ArrayList<>();
    private String writingAnswer = "";

    private final MutableLiveData<Integer> _currentIndex = new MutableLiveData<>(0);
    public LiveData<Integer> getCurrentIndex() { return _currentIndex; }

    private final MutableLiveData<PlacementQuestion> _currentQuestion = new MutableLiveData<>();
    public LiveData<PlacementQuestion> getCurrentQuestion() { return _currentQuestion; }

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public LiveData<Boolean> isLoading() { return _isLoading; }

    private final MutableLiveData<Boolean> _testComplete = new MutableLiveData<>(false);
    public LiveData<Boolean> getTestComplete() { return _testComplete; }

    private final MutableLiveData<TestResult> _testResult = new MutableLiveData<>();
    public LiveData<TestResult> getTestResult() { return _testResult; }

    @Inject
    public PlacementTestViewModel(
            EvaluateWritingUseCase evaluateWritingUseCase,
            MasteryRepository masteryRepository,
            UserStatsRepository userStatsRepository,
            AuthRepository authRepository,
            UserRepository userRepository) {
        this.evaluateWritingUseCase = evaluateWritingUseCase;
        this.masteryRepository = masteryRepository;
        this.userStatsRepository = userStatsRepository;
        this.authRepository = authRepository;
        this.userRepository = userRepository;
        initializeQuestions();
        _currentQuestion.setValue(questions.get(0));
    }

    private void initializeQuestions() {
        // Survey Questions (1-3)
        questions.add(new PlacementQuestion(
                "Which skill do you want to improve the most?",
                new String[]{"Reading", "Writing"},
                -1, PlacementQuestion.Type.SURVEY));

        questions.add(new PlacementQuestion(
                "Have you ever taken an IELTS/TOEIC test?",
                new String[]{"Never", "Below 5.0/500", "5.0-6.5/500-800", "Above 6.5/800"},
                -1, PlacementQuestion.Type.SURVEY));

        questions.add(new PlacementQuestion(
                "What is your target score?",
                new String[]{"Basic (4.0-5.0)", "Intermediate (5.5-6.0)", "Upper (6.5-7.0)", "Advanced (7.5+)"},
                -1, PlacementQuestion.Type.SURVEY));

        // Reading Questions (4-9)
        questions.add(new PlacementQuestion(
                "The word 'ubiquitous' in the sentence means:\n\n\"Smartphones have become ubiquitous in modern society.\"",
                new String[]{"Rare", "Expensive", "Found everywhere", "Dangerous"},
                2, PlacementQuestion.Type.READING));

        questions.add(new PlacementQuestion(
                "Choose the correct sentence:",
                new String[]{
                        "If I would know, I would tell you.",
                        "If I knew, I would tell you.",
                        "If I know, I would tell you.",
                        "If I known, I would tell you."
                },
                1, PlacementQuestion.Type.READING));

        questions.add(new PlacementQuestion(
                "The main purpose of the passage is to:\n\n\"Climate change represents one of the most significant challenges facing humanity. Scientists agree that immediate action is necessary to prevent catastrophic consequences.\"",
                new String[]{"Entertain readers", "Describe a problem", "Sell a product", "Tell a story"},
                1, PlacementQuestion.Type.READING));

        questions.add(new PlacementQuestion(
                "Which word best completes the sentence?\n\n\"Despite the heavy rain, the team _____ to complete the project on time.\"",
                new String[]{"managed", "managing", "manages", "manage"},
                0, PlacementQuestion.Type.READING));

        questions.add(new PlacementQuestion(
                "What does 'unprecedented' mean in this context?\n\n\"The pandemic caused unprecedented disruption to global supply chains.\"",
                new String[]{"Expected", "Never happened before", "Frequent", "Minor"},
                1, PlacementQuestion.Type.READING));

        questions.add(new PlacementQuestion(
                "According to the text, what is the author's attitude?\n\n\"While technology offers many benefits, we must be cautious about its impact on personal relationships and mental health.\"",
                new String[]{"Completely negative", "Balanced and cautious", "Extremely positive", "Indifferent"},
                1, PlacementQuestion.Type.READING));

        // Writing Question (10)
        questions.add(new PlacementQuestion(
                "Write a short paragraph (50-80 words) answering this question:\n\n\"Do you think technology has made our lives better or worse? Give reasons for your answer.\"",
                new String[]{}, // No options for writing
                -1, PlacementQuestion.Type.WRITING));
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public void selectAnswer(int answerIndex) {
        int currentIdx = _currentIndex.getValue() != null ? _currentIndex.getValue() : 0;
        
        // Ensure userAnswers list has enough capacity
        while (userAnswers.size() <= currentIdx) {
            userAnswers.add(-1);
        }
        userAnswers.set(currentIdx, answerIndex);
    }

    public void setWritingAnswer(String answer) {
        this.writingAnswer = answer;
    }

    public void nextQuestion() {
        int currentIdx = _currentIndex.getValue() != null ? _currentIndex.getValue() : 0;
        if (currentIdx < questions.size() - 1) {
            currentIdx++;
            _currentIndex.setValue(currentIdx);
            _currentQuestion.setValue(questions.get(currentIdx));
        }
    }

    public void previousQuestion() {
        int currentIdx = _currentIndex.getValue() != null ? _currentIndex.getValue() : 0;
        if (currentIdx > 0) {
            currentIdx--;
            _currentIndex.setValue(currentIdx);
            _currentQuestion.setValue(questions.get(currentIdx));
        }
    }

    public void finishTest() {
        _isLoading.setValue(true);

        // Calculate reading score
        int correctReadingAnswers = 0;
        int totalReadingQuestions = 0;
        
        for (int i = 0; i < questions.size(); i++) {
            PlacementQuestion q = questions.get(i);
            if (q.getType() == PlacementQuestion.Type.READING) {
                totalReadingQuestions++;
                if (i < userAnswers.size() && userAnswers.get(i) == q.getCorrectAnswer()) {
                    correctReadingAnswers++;
                }
            }
        }

        double readingScore = totalReadingQuestions > 0 
                ? (correctReadingAnswers * 100.0 / totalReadingQuestions) 
                : 0;

        // Evaluate writing with AI
        if (writingAnswer != null && !writingAnswer.trim().isEmpty()) {
            evaluateWritingAndFinish(readingScore);
        } else {
            // No writing answer, use only reading score
            completeTest(readingScore, 0);
        }
    }

    private void evaluateWritingAndFinish(double readingScore) {
        String prompt = "Technology and its impact on life";
        
        Futures.addCallback(
                evaluateWritingUseCase.execute("Placement Test", prompt, writingAnswer),
                new FutureCallback<GenerateContentResponse>() {
                    @Override
                    public void onSuccess(GenerateContentResponse result) {
                        try {
                            String text = result.getText();
                            // Extract JSON from response
                            int start = text.indexOf("{");
                            int end = text.lastIndexOf("}") + 1;
                            if (start >= 0 && end > start) {
                                String jsonStr = text.substring(start, end);
                                JSONObject json = new JSONObject(jsonStr);
                                double overallBand = json.getDouble("overallBand");
                                double writingScore = (overallBand / 9.0) * 100;
                                completeTest(readingScore, writingScore);
                            } else {
                                completeTest(readingScore, 50); // Default if parsing fails
                            }
                        } catch (Exception e) {
                            completeTest(readingScore, 50); // Default if error
                        }
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        completeTest(readingScore, 50); // Default if API fails
                    }
                },
                executor
        );
    }

    private void completeTest(double readingScore, double writingScore) {
        double overallScore = (readingScore * 0.5) + (writingScore * 0.5);
        
        // Determine proficiency level and initial mastery
        String level;
        double initialMastery;
        
        if (overallScore >= 81) {
            level = "Advanced";
            initialMastery = 0.7;
        } else if (overallScore >= 61) {
            level = "Upper-Intermediate";
            initialMastery = 0.5;
        } else if (overallScore >= 41) {
            level = "Intermediate";
            initialMastery = 0.3;
        } else {
            level = "Beginner";
            initialMastery = 0.1;
        }

        TestResult result = new TestResult(readingScore, writingScore, overallScore, level);
        
        // Save mastery and stats if user is authenticated
        String userId = authRepository.getCurrentUser() != null ? authRepository.getCurrentUser().getUid() : "guest";
        
        saveMastery(userId, "reading", initialMastery);
        saveMastery(userId, "writing", initialMastery);
        
        // Initialize UserStats
        initializeUserStats(userId, overallScore);
        
        // Mark placement test as completed
        markPlacementTestCompleted(userId);

        _isLoading.postValue(false);
        _testResult.postValue(result);
        _testComplete.postValue(true);
    }

    private void saveMastery(String userId, String skillTagId, double probability) {
        executor.execute(() -> {
            Mastery mastery = new Mastery(userId, skillTagId, probability, Timestamp.now());
            masteryRepository.updateMastery(mastery);
        });
    }

    private void initializeUserStats(String userId, double overallScore) {
        userStatsRepository.getUserStats(userId, stats -> {
            stats.setTotalExercises(1); // Placement test counts as 1
            stats.setAccuracy((int) overallScore);
            stats.setCompletedToday(1);
            stats.setLastActiveTimestamp(System.currentTimeMillis());
            userStatsRepository.updateStats(stats);
        });
    }
    
    private void markPlacementTestCompleted(String userId) {
        if (userId == null || userId.equals("guest")) {
            return; // Don't save for guest users
        }
        executor.execute(() -> {
            userRepository.markPlacementTestCompleted(userId);
        });
    }

    // Inner classes
    public static class TestResult {
        public final double readingScore;
        public final double writingScore;
        public final double overallScore;
        public final String level;

        public TestResult(double readingScore, double writingScore, double overallScore, String level) {
            this.readingScore = readingScore;
            this.writingScore = writingScore;
            this.overallScore = overallScore;
            this.level = level;
        }
    }

    public static class PlacementQuestion {
        public enum Type { SURVEY, READING, WRITING }

        private final String text;
        private final String[] options;
        private final int correctAnswer;
        private final Type type;

        public PlacementQuestion(String text, String[] options, int correctAnswer, Type type) {
            this.text = text;
            this.options = options;
            this.correctAnswer = correctAnswer;
            this.type = type;
        }

        public String getText() { return text; }
        public String[] getOptions() { return options; }
        public int getCorrectAnswer() { return correctAnswer; }
        public Type getType() { return type; }
    }
}
