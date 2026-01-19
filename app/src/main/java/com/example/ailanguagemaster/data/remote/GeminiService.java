package com.example.ailanguagemaster.data.remote;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.ListenableFuture;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
public class GeminiService {
    private final GenerativeModelFutures model;

    @Inject
    public GeminiService(@Named("gemini_api_key") String apiKey) {
        GenerativeModel gm = new GenerativeModel("gemini-2.5-flash", apiKey);
        this.model = GenerativeModelFutures.from(gm);
    }

    public ListenableFuture<GenerateContentResponse> evaluateWriting(String prompt) {
        Content content = new Content.Builder()
                .addText(prompt)
                .build();
        return model.generateContent(content);
    }

    public ListenableFuture<GenerateContentResponse> explainReading(String passage, String question, String answer) {
        String prompt = "Passage: " + passage + "\nQuestion: " + question + "\nStudent Answer: " + answer + 
                "\nExplain why this answer is correct or incorrect based on the passage.";
        Content content = new Content.Builder()
                .addText(prompt)
                .build();
        return model.generateContent(content);
    }
}
