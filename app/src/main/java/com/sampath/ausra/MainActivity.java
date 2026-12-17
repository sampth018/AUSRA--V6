package com.sampath.ausra;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.Manifest;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.widget.*;
import android.graphics.Color;
import android.view.Gravity;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends Activity {
    TextView output;
    SpeechRecognizer recognizer;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28, 28, 28, 28);
        layout.setBackgroundColor(Color.rgb(12, 8, 24));

        TextView title = new TextView(this);
        title.setText("AUSRA V6");
        title.setTextSize(34);
        title.setTextColor(Color.rgb(190, 120, 255));
        title.setGravity(Gravity.CENTER);

        output = new TextView(this);
        output.setText("Hello. I am AUSRA.\nYour assistant is ready.");
        output.setTextSize(19);
        output.setTextColor(Color.WHITE);
        output.setGravity(Gravity.CENTER);
        output.setPadding(10, 40, 10, 40);

        Button listen = new Button(this);
        listen.setText("TALK TO AUSRA");

        layout.addView(title);
        layout.addView(output);
        layout.addView(listen);
        setContentView(layout);

        listen.setOnClickListener(v -> startListening());
    }

    private void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO}, 10);
            return;
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            output.setText("Speech recognition is unavailable.");
            return;
        }

        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);

        recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
            public void onReadyForSpeech(Bundle b) {
                output.setText("Listening...");
            }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) {
                output.setText("Couldn't hear you. Please try again.");
            }
            public void onResults(Bundle b) {
                ArrayList<String> results =
                    b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (results != null && !results.isEmpty())
                    output.setText("You said:\n" + results.get(0));
            }
            public void onPartialResults(Bundle b) {}
            public void onEvent(int e, Bundle b) {}
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        recognizer.startListening(intent);
    }

    @Override
    protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        super.onDestroy();
    }
}
