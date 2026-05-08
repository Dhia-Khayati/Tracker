package com.tracker.tracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tracker.tracker.adapters.HabitAdapter;
import com.tracker.tracker.models.Habit;
import com.tracker.tracker.utils.AiModule;
import com.tracker.tracker.utils.WeatherApi;

import com.tracker.tracker.models.AiAdvice;
import com.tracker.tracker.models.HabitLog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvHabits;
    private HabitAdapter adapter;
    private List<Habit> habitList;
    private List<Habit> allHabits;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TextView tvProgress, tvAiAdvice;
    private ProgressBar progressBar;
    private boolean isRaining = false;
    private String currentFilter = "Tout";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        tvProgress = findViewById(R.id.tvProgress);
        tvAiAdvice = findViewById(R.id.tvAiAdvice);
        progressBar = findViewById(R.id.progressBar);
        rvHabits = findViewById(R.id.rvHabits);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        findViewById(R.id.btnFilterAll).setOnClickListener(v -> setFilter("Tout"));
        findViewById(R.id.btnFilterSport).setOnClickListener(v -> setFilter("Sport"));
        findViewById(R.id.btnFilterHealth).setOnClickListener(v -> setFilter("Santé"));
        findViewById(R.id.btnFilterWork).setOnClickListener(v -> setFilter("Travail"));

        rvHabits.setLayoutManager(new LinearLayoutManager(this));
        habitList = new ArrayList<>();
        allHabits = new ArrayList<>();
        adapter = new HabitAdapter(habitList, this::updateHabitStatus, this::showHabitOptions);
        rvHabits.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddHabitActivity.class)));

        fetchWeather();
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@androidx.annotation.NonNull android.view.MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_new_day) {
            resetDay();
            return true;
        } else if (id == R.id.action_stats) {
            startActivity(new Intent(this, StatsActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void resetDay() {
        for (Habit habit : allHabits) {
            habit.setDone(0);
            db.collection("habits").document(habit.getId()).update("done", 0);
        }
        applyFilterAndSort();
        Toast.makeText(this, "Nouvelle journée ! Tout est remis à zéro.", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHabits();
    }

    private void fetchWeather() {
        WeatherApi.checkRain(new WeatherApi.WeatherCallback() {
            @Override
            public void onResult(boolean raining) {
                isRaining = raining;
                updateAiAdvice();
            }

            @Override
            public void onError(Exception e) {
                isRaining = false;
                updateAiAdvice();
            }
        });
    }

    private void setFilter(String filter) {
        currentFilter = filter;
        applyFilterAndSort();
    }

    private void loadHabits() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("habits").whereEqualTo("userId", userId).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        allHabits.clear();
                        for (DocumentSnapshot doc : task.getResult()) {
                            Habit habit = doc.toObject(Habit.class);
                            allHabits.add(habit);
                        }
                        applyFilterAndSort();
                    } else {
                        Toast.makeText(this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void applyFilterAndSort() {
        habitList.clear();
        for (Habit h : allHabits) {
            if (currentFilter.equals("Tout") || (h.getCategory() != null && h.getCategory().equals(currentFilter))) {
                habitList.add(h);
            }
        }

        Collections.sort(habitList, (h1, h2) -> {
            if (h1.getDone() != h2.getDone()) {
                return h1.getDone() - h2.getDone();
            }
            return getPriorityValue(h2.getPriority()) - getPriorityValue(h1.getPriority());
        });

        adapter.notifyDataSetChanged();
        updateProgress();
    }

    private int getPriorityValue(String priority) {
        if (priority == null) return 1;
        switch (priority) {
            case "Haute": return 3;
            case "Normale": return 2;
            case "Basse": return 1;
            default: return 1;
        }
    }

    private void updateHabitStatus(Habit habit, boolean isChecked) {
        habit.setDone(isChecked ? 1 : 0);
        db.collection("habits").document(habit.getId())
                .update("done", habit.getDone())
                .addOnSuccessListener(aVoid -> {
                    applyFilterAndSort();
                    logHabitAction(habit.getId(), isChecked);
                });
    }

    private void logHabitAction(String habitId, boolean isChecked) {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        HabitLog log = new HabitLog(mAuth.getCurrentUser().getUid(), habitId, date, isChecked);
        db.collection("habitLogs").add(log);
    }

    private void showHabitOptions(Habit habit) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Options")
                .setItems(new String[]{"Modifier", "Supprimer"}, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(this, AddHabitActivity.class);
                        intent.putExtra("habitId", habit.getId());
                        intent.putExtra("habitName", habit.getName());
                        intent.putExtra("habitDesc", habit.getDescription());
                        startActivity(intent);
                    } else {
                        db.collection("habits").document(habit.getId()).delete()
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Habitude supprimée", Toast.LENGTH_SHORT).show();
                                    loadHabits();
                                });
                    }
                }).show();
    }

    private void updateProgress() {
        int percentage = 0;
        boolean hasSportHabit = false;

        if (!habitList.isEmpty()) {
            int total = habitList.size();
            int doneCount = 0;

            for (Habit h : habitList) {
                if (h.getDone() > 0) doneCount++;
                String nameLower = h.getName().toLowerCase();
                if (nameLower.contains("sport") || nameLower.contains("courir") || nameLower.contains("gym")) {
                    hasSportHabit = true;
                }
            }
            percentage = (doneCount * 100) / total;
        }

        progressBar.setProgress(percentage);
        tvProgress.setText("Progression du jour : " + percentage + "%");

        String advice = AiModule.getAdvice(percentage, isRaining, hasSportHabit);
        tvAiAdvice.setText(advice);
        
        // Log AI Advice
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        AiAdvice aiAdviceObj = new AiAdvice(mAuth.getCurrentUser().getUid(), advice, date);
        db.collection("aiAdvices").add(aiAdviceObj);
    }

    private void updateAiAdvice() {
        updateProgress(); // Re-calculates and applies advice with latest weather
    }
}
