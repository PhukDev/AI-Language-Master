package com.example.ailanguagemaster.domain.usecase;

import com.example.ailanguagemaster.data.remote.GeminiService;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.ListenableFuture;

import javax.inject.Inject;

public class EvaluateWritingUseCase {
    private final GeminiService geminiService;

    @Inject
    public EvaluateWritingUseCase(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public ListenableFuture<GenerateContentResponse> execute(String exerciseTitle, String exerciseContext, String userContent) {
        String prompt = "You are an expert IELTS examiner. Evaluate the student's writing submission.\n\n" +
                "Exercise Title: " + exerciseTitle + "\n" +
                "Task Context: " + exerciseContext + "\n" +
                "Student's Submission: " + userContent + "\n\n" +
                "Provide the evaluation ONLY as a JSON object with the following fields:\n" +
                "- taskResponse: score out of 9.0 (double)\n" +
                "- coherenceCohesion: score out of 9.0 (double)\n" +
                "- lexicalResource: score out of 9.0 (double)\n" +
                "- grammarRangeAccuracy: score out of 9.0 (double)\n" +
                "- overallBand: overall band score out of 9.0 (double)\n" +
                "- detailedFeedback: comprehensive string explaining the scores and suggestions for improvement.\n" +
                "- vocabularySuggestions: a list of better vocabulary alternatives used in the text.";
        return geminiService.evaluateWriting(prompt);
    }
}
