package com.example.mood_ia;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextEntry;
    private Button buttonAnalyze;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextEntry = findViewById(R.id.editTextEntry);
        buttonAnalyze = findViewById(R.id.buttonAnalyze);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setSelectedItemId(R.id.nav_journal); // page active
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_history) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
                return true;
            }
            return true;
        });

        buttonAnalyze.setOnClickListener(view -> {
            String journalText = editTextEntry.getText().toString().trim();

            if (journalText.isEmpty()) {
                Toast.makeText(MainActivity.this, "Écris quelque chose !", Toast.LENGTH_SHORT).show();
                return;
            }

            HuggingFaceClient.analyzeText(journalText, new HuggingFaceClient.EmotionCallback() {
                @Override
                public void onSuccess(String label) {
                    runOnUiThread(() -> {
                        String emotion = mapSentimentToEmotion(label);
                        saveJournalEntry(journalText, emotion);


                        Toast.makeText(MainActivity.this, "Entrée enregistrée avec succès ✅", Toast.LENGTH_SHORT).show();


                        editTextEntry.setText("");
                    });
                }

                @Override
                public void onFailure(Exception e) {
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Erreur : " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
    }

    private void saveJournalEntry(String text, String emotion) {
        SharedPreferences prefs = getSharedPreferences("JournalPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        long timestamp = System.currentTimeMillis();
        String entry = text + "##" + emotion;

        editor.putString("entry_" + timestamp, entry);
        editor.apply();
    }


    private String mapSentimentToEmotion(String label) {
        switch (label.toLowerCase(Locale.ROOT)) {
            case "1 star":
                return "Tristesse 😢";
            case "2 stars":
                return "Mécontentement 😐";
            case "3 stars":
                return "Neutre 😶";
            case "4 stars":
                return "Content 😄";
            case "5 stars":
                return "Joie 🤩";
            default:
                return label;
        }
    }
}
