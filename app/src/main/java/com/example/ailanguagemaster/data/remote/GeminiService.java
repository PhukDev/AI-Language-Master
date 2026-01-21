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
        String prompt = "You are a language learning assistant. A student has answered a reading comprehension question.\n\n" +
                "Passage: " + passage + "\n\n" +
                "Question: " + question + "\n" +
                "Student's Answer: " + answer + "\n\n" +
                "Please explain whether the answer is correct or incorrect.\n\n" +
                "IMPORTANT FORMATTING RULES:\n" +
                "1. Provide your explanation in an INTERLEAVED BILINGUAL format.\n" +
                "2. For EACH point of explanation, write the English sentence first, then IMMEDIATELY follow it with the Vietnamese translation in parentheses or on the next line.\n" +
                "3. Example format:\n" +
                "   - The answer is correct because the passage mentions... (Đáp án đúng vì đoạn văn có đề cập...)\n" +
                "   - The key phrase 'climate change' in paragraph 2... (Cụm từ quan trọng 'climate change' ở đoạn 2...)\n" +
                "4. Be specific about which part of the passage supports the answer.";
        Content content = new Content.Builder()
                .addText(prompt)
                .build();
        return model.generateContent(content);
    }
}
