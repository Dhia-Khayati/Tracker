package com.tracker.tracker;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.tracker.tracker.models.Habit;

public class AddHabitActivity extends AppCompatActivity {

    private EditText etHabitName, etHabitDesc;
    private Spinner spinnerCategory;
    private RadioGroup rgPriority;
    private Button btnSaveHabit;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String habitId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etHabitName = findViewById(R.id.etHabitName);
        etHabitDesc = findViewById(R.id.etHabitDesc);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        rgPriority = findViewById(R.id.rgPriority);
        btnSaveHabit = findViewById(R.id.btnSaveHabit);

        String[] categories = {"Sport", "Santé", "Travail", "Études", "Relaxation", "Autre"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        if (getIntent().hasExtra("habitId")) {
            habitId = getIntent().getStringExtra("habitId");
            etHabitName.setText(getIntent().getStringExtra("habitName"));
            etHabitDesc.setText(getIntent().getStringExtra("habitDesc"));
            btnSaveHabit.setText("Modifier");
        }

        btnSaveHabit.setOnClickListener(v -> saveHabit());
    }

    private void saveHabit() {
        String name = etHabitName.getText().toString().trim();
        String desc = etHabitDesc.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Le titre est obligatoire", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        String category = spinnerCategory.getSelectedItem().toString();
        int selectedRadioId = rgPriority.getCheckedRadioButtonId();
        RadioButton selectedRadio = findViewById(selectedRadioId);
        String priority = selectedRadio != null ? selectedRadio.getText().toString() : "Normale";

        if (habitId == null) {
            // Ajout
            Habit habit = new Habit(userId, name, desc, 1, 0, category, priority);
            db.collection("habits").add(habit)
                    .addOnSuccessListener(documentReference -> {
                        habit.setId(documentReference.getId());
                        db.collection("habits").document(habit.getId()).set(habit);
                        Toast.makeText(this, "Habitude ajoutée", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Erreur", Toast.LENGTH_SHORT).show());
        } else {
            // Modification
            db.collection("habits").document(habitId)
                    .update("name", name, "description", desc, "category", category, "priority", priority)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Habitude modifiée", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Erreur", Toast.LENGTH_SHORT).show());
        }
    }
}
