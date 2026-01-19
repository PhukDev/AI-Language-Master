package com.example.ailanguagemaster.data.remote;

import android.content.Context;
import android.net.Uri;

import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;

@Singleton
public class OCRService {
    private final Context context;
    private final TextRecognizer recognizer;

    @Inject
    public OCRService(@ApplicationContext Context context) {
        this.context = context;
        this.recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
    }

    public Task<Text> extractTextFromImage(Uri uri) throws IOException {
        InputImage image = InputImage.fromFilePath(context, uri);
        return recognizer.process(image);
    }
}
