package com.example.safeherai.services;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

import java.util.ArrayList;
import java.util.Locale;

public class VoiceTriggerService {
    private final SpeechRecognizer speechRecognizer;
    private final Intent recognizerIntent;
    private VoiceTriggerListener listener;
    private String targetPhrase = "help me";
    private boolean isListening = false;

    public interface VoiceTriggerListener {
        void onPhraseMatched(String matchedPhrase);
        void onError(String error);
    }

    public VoiceTriggerService(Context context, VoiceTriggerListener listener) {
        this.listener = listener;
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);
        recognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);

        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {}

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onError(int error) {
                if (isListening) {
                    // Restart listening for continuous user-controlled mode
                    startListening();
                }
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null) {
                    for (String match : matches) {
                        if (match.toLowerCase(Locale.ROOT).contains(targetPhrase.toLowerCase(Locale.ROOT))) {
                            if (listener != null) {
                                listener.onPhraseMatched(match);
                            }
                            break;
                        }
                    }
                }
                if (isListening) {
                    startListening();
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });
    }

    public void setTargetPhrase(String phrase) {
        if (phrase != null && !phrase.isEmpty()) {
            this.targetPhrase = phrase;
        }
    }

    public void startListening() {
        if (!isListening) {
            isListening = true;
            try {
                speechRecognizer.startListening(recognizerIntent);
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        }
    }

    public void stopListening() {
        isListening = false;
        try {
            speechRecognizer.stopListening();
        } catch (Exception ignored) {}
    }

    public void destroy() {
        stopListening();
        try {
            speechRecognizer.destroy();
        } catch (Exception ignored) {}
    }
}
