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
                "- detailedFeedback: a comprehensive string with the following STRUCTURED FORMAT:\n\n" +
                "  **📝 Task Response (Hoàn thành yêu cầu đề bài):**\n" +
                "  [Giải thích hoàn toàn bằng TIẾNG VIỆT về việc bài viết có đáp ứng yêu cầu đề bài hay không, có luận điểm rõ ràng không, có phát triển ý đầy đủ không.]\n\n" +
                "  **🔗 Coherence & Cohesion (Mạch lạc và liên kết):**\n" +
                "  [Trích dẫn nguyên văn TIẾNG ANH các đoạn/câu bị lỗi về mạch lạc hoặc liên kết, sau đó giải thích tại sao bằng TIẾNG VIỆT. Ví dụ: '\"Technology is good. Student can learn.\" → Hai câu này thiếu từ nối, cần thêm liên từ như \"Therefore\" hoặc \"As a result\".']\n\n" +
                "  **📚 Lexical Resource (Vốn từ vựng):**\n" +
                "  [Liệt kê các từ/cụm từ yếu kém trong bài, sau đó gợi ý từ vựng phù hợp hơn. Format: 'Từ yếu → Gợi ý tốt hơn'. Ví dụ: 'good → beneficial/advantageous', 'bad → detrimental/harmful'.]\n\n" +
                "  **✏️ Grammar Range & Accuracy (Ngữ pháp):**\n" +
                "  [Chỉ ra các lỗi ngữ pháp cụ thể, giải thích lỗi bằng TIẾNG VIỆT, và cung cấp câu đã sửa. Format: '❌ \"Câu sai\" → Giải thích lỗi bằng tiếng Việt → ✓ \"Câu đã sửa đúng\"'.]\n\n" +
                "- vocabularySuggestions: a list of better vocabulary alternatives (array of strings).";
        return geminiService.evaluateWriting(prompt);
    }
}
