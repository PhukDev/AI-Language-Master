package com.example.ailanguagemaster.domain.usecase;

import com.example.ailanguagemaster.data.remote.GeminiService;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.ListenableFuture;

import javax.inject.Inject;

public class ReadingAssistantUseCase {
    private final GeminiService geminiService;

    @Inject
    public ReadingAssistantUseCase(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public ListenableFuture<GenerateContentResponse> summarize(String content) {
        String prompt = "Summarize the following text into key bullet points:\n\n" + content;
        return geminiService.evaluateWriting(prompt);
    }

    public ListenableFuture<GenerateContentResponse> explainAnswer(String content, String question, String answer) {
        return geminiService.explainReading(content, question, answer);
    }
}
