package com.example.ailanguagemaster.domain.usecase;

import android.net.Uri;

import com.example.ailanguagemaster.data.remote.OCRService;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.text.Text;

import java.io.IOException;

import javax.inject.Inject;

public class OCRUseCase {
    private final OCRService ocrService;

    @Inject
    public OCRUseCase(OCRService ocrService) {
        this.ocrService = ocrService;
    }

    public Task<Text> execute(Uri uri) throws IOException {
        return ocrService.extractTextFromImage(uri);
    }
}
