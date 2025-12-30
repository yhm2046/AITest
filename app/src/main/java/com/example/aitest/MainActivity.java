// MainActivity.java
package com.example.aitest;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final int SPEECH_REQUEST_CODE = 101;

    private Button btnStartListening;
    private Button btnDetectLanguage;
    private EditText etInput;
    private TextView tvResult;
    private TextView tvLanguage;
    private TextView tvConfidence;
    private SpeechRecognizer speechRecognizer;
    private LanguageDetector languageDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        initializeLanguageDetector();
        checkPermissions();
    }

    private void initializeViews() {
        btnStartListening = findViewById(R.id.btn_start_listening);
        btnDetectLanguage = findViewById(R.id.btn_detect_language);
        etInput = findViewById(R.id.et_input);
        tvResult = findViewById(R.id.tv_result);
        tvLanguage = findViewById(R.id.tv_language);
        tvConfidence = findViewById(R.id.tv_confidence);

        btnStartListening.setOnClickListener(v -> startSpeechRecognition());
        btnDetectLanguage.setOnClickListener(v -> detectLanguageFromText());
    }

    private void initializeLanguageDetector() {
        languageDetector = new LanguageDetector();
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.RECORD_AUDIO},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void startSpeechRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "请说话...");

        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE);
            btnStartListening.setText("监听中...");
        } catch (Exception e) {
            Toast.makeText(this, "语音识别不可用", Toast.LENGTH_SHORT).show();
        }
    }

    private void detectLanguageFromText() {
        String text = etInput.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "请输入文本", Toast.LENGTH_SHORT).show();
            return;
        }

        LanguageDetector.DetectionResult result = languageDetector.detectLanguage(text);
        displayResult(text, result);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST_CODE && resultCode == RESULT_OK) {
            ArrayList<String> matches = data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS);

            if (matches != null && !matches.isEmpty()) {
                String recognizedText = matches.get(0);
                etInput.setText(recognizedText);

                LanguageDetector.DetectionResult result =
                        languageDetector.detectLanguage(recognizedText);
                displayResult(recognizedText, result);
            }

            btnStartListening.setText("开始监听");
        }
    }

    private void displayResult(String text, LanguageDetector.DetectionResult result) {
        tvResult.setText("识别文本: " + text);
        tvLanguage.setText("语言: " + result.getLanguageName() +
                " (" + result.getLanguageCode() + ")");
        tvConfidence.setText(String.format("置信度: %.2f%%",
                result.getConfidence() * 100));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "权限已授予", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "需要麦克风权限", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
    }
}

