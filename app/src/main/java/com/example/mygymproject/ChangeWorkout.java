package com.example.mygymproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ChangeWorkout extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_change_workout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent getIntent = getIntent();
        String workoutId = getIntent.getStringExtra("WorkoutId");

        FirebaseFirestore db;
        db = FirebaseFirestore.getInstance();
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DocumentReference doc = db.collection("users").document(uid).collection("workouts").document(workoutId);


        EditText etName = findViewById(R.id.etName);
        EditText etTrainer = findViewById(R.id.etTrainer);
        EditText etDay = findViewById(R.id.etDay);
        EditText etMinutes = findViewById(R.id.etMinutes);

        etName.setText(getIntent.getStringExtra("Name"));
        etTrainer.setText(getIntent.getStringExtra("Trainer"));
        etDay.setText(Integer.toString(getIntent.getIntExtra("Day", 0)));
        etMinutes.setText(Integer.toString(getIntent.getIntExtra("Minutes", 0)));


        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            finish();
        });

        Button btnUpdate = findViewById(R.id.btnUpdate);

        btnUpdate.setOnClickListener(v -> {
            String newName = etName.getText().toString();
            String newTrainer = etTrainer.getText().toString();
            int newDay = Integer.parseInt(etDay.getText().toString());
            int newMinutes = Integer.parseInt(etMinutes.getText().toString());

            Map<String, Object> data = new HashMap<>();
            data.put("name", newName);
            data.put("trainer", newTrainer);
            data.put("day", newDay);
            data.put("minutes", newMinutes);

            doc.update(data);
            finish();
        });



    }
}