package com.example.mood_ia;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.*;

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout historyByDayLayout;
    private Spinner monthSpinner;
    private String currentSelectedMonth = "Tous";

    private Map<String, List<String>> entriesByDate = new LinkedHashMap<>();
    private List<String> availableMonths = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyByDayLayout = findViewById(R.id.historyByDayLayout);
        monthSpinner = findViewById(R.id.monthSpinner);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_history);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_journal) {
                Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            }
            return true;
        });

        loadEntries();
        setupMonthFilter();
        displayEntriesFilteredByMonth();
    }

    private void loadEntries() {
        SharedPreferences prefs = getSharedPreferences("JournalPrefs", MODE_PRIVATE);
        Map<String, ?> allEntries = prefs.getAll();

        Map<Date, List<String>> unsortedMap = new HashMap<>();
        Set<String> monthsSet = new TreeSet<>();

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        for (String key : allEntries.keySet()) {
            if (!key.startsWith("entry_")) continue;

            String value = (String) allEntries.get(key);
            if (value == null || !value.contains("##")) continue;

            String[] parts = value.split("##");
            if (parts.length != 2) continue;

            long timestamp = Long.parseLong(key.replace("entry_", ""));
            Date date = new Date(timestamp);
            String dayKey = dateFormat.format(date);
            String monthKey = new SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(date);

            monthsSet.add(monthKey);

            try {
                Date parsedDate = dateFormat.parse(dayKey);
                if (parsedDate != null) {
                    unsortedMap.computeIfAbsent(parsedDate, k -> new ArrayList<>()).add(value);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        List<Date> sortedDates = new ArrayList<>(unsortedMap.keySet());
        sortedDates.sort(Collections.reverseOrder());

        entriesByDate.clear();
        for (Date date : sortedDates) {
            String key = dateFormat.format(date);
            entriesByDate.put(key, unsortedMap.get(date));
        }

        availableMonths.clear();
        availableMonths.add("Tous");
        availableMonths.addAll(monthsSet);
    }

    private void setupMonthFilter() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, availableMonths);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        monthSpinner.setAdapter(adapter);

        monthSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentSelectedMonth = availableMonths.get(position);
                displayEntriesFilteredByMonth();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void displayEntriesFilteredByMonth() {
        historyByDayLayout.removeAllViews();

        for (String day : entriesByDate.keySet()) {
            List<String> entries = entriesByDate.get(day);
            Map<String, Integer> emotionCount = new HashMap<>();

            String dayMonth = day.substring(3);
            if (!currentSelectedMonth.equals("Tous") && !dayMonth.equals(currentSelectedMonth)) {
                continue;
            }

            CardView cardView = new CardView(this);
            CardView.LayoutParams cardParams = new CardView.LayoutParams(
                    CardView.LayoutParams.MATCH_PARENT,
                    CardView.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, 32);
            cardView.setLayoutParams(cardParams);
            cardView.setRadius(20);
            cardView.setCardElevation(8);
            cardView.setUseCompatPadding(true);
            cardView.setContentPadding(32, 32, 32, 32);
            cardView.setCardBackgroundColor(Color.WHITE);

            LinearLayout contentLayout = new LinearLayout(this);
            contentLayout.setOrientation(LinearLayout.VERTICAL);

            TextView dayTitle = new TextView(this);
            dayTitle.setText("📅 " + day);
            dayTitle.setTextSize(20);
            dayTitle.setTextColor(Color.BLACK);
            dayTitle.setTypeface(null, Typeface.BOLD);
            dayTitle.setPadding(0, 0, 0, 24);
            contentLayout.addView(dayTitle);

            for (String entry : entries) {
                String[] parts = entry.split("##");
                String text = parts[0];
                String emotion = parts[1];

                emotionCount.put(emotion, emotionCount.getOrDefault(emotion, 0) + 1);

                TextView entryView = new TextView(this);
                entryView.setText("📝 " + text + "\n💬 Émotion : " + emotion);
                entryView.setTextSize(16);
                entryView.setTextColor(Color.DKGRAY);
                entryView.setPadding(0, 0, 0, 24);
                contentLayout.addView(entryView);
            }

            String dominant = getMostFrequentEmotion(emotionCount);
            TextView summary = new TextView(this);
            summary.setText("📊 Émotion dominante : " + dominant);
            summary.setTextSize(17);
            summary.setTextColor(Color.parseColor("#3F51B5"));
            summary.setTypeface(null, Typeface.BOLD_ITALIC);
            summary.setPadding(0, 8, 0, 0);
            contentLayout.addView(summary);

            cardView.addView(contentLayout);
            historyByDayLayout.addView(cardView);
        }
    }

    private String getMostFrequentEmotion(Map<String, Integer> countMap) {
        String maxKey = null;
        int maxVal = 0;
        for (Map.Entry<String, Integer> entry : countMap.entrySet()) {
            if (entry.getValue() > maxVal) {
                maxVal = entry.getValue();
                maxKey = entry.getKey();
            }
        }
        return maxKey != null ? maxKey : "Aucune donnée";
    }
}
