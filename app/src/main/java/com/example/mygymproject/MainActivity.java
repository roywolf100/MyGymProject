package com.example.mygymproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mygymproject.LoginActivity;
import com.example.mygymproject.R;
import com.example.mygymproject.Workout;
import com.example.mygymproject.WorkoutsAdapter;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String uid;
    ArrayList<Workout> workouts = new ArrayList<>();
    WorkoutsAdapter adapter;
    EditText etName, etTrainer, etMinutes, etDay;
    TextView tvStatus;
    ListView lvWorkouts;
    String searchText;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        etName = findViewById(R.id.etName);
        etTrainer = findViewById(R.id.etTrainer);
        etDay = findViewById(R.id.etDay);
        etMinutes = findViewById(R.id.etMinutes);

        tvStatus = findViewById(R.id.tvStatus);
        lvWorkouts = findViewById(R.id.lvWorkouts);

        adapter = new WorkoutsAdapter(this, workouts);
        lvWorkouts.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> {
                addWorkout();
        });

        lvWorkouts.setOnItemLongClickListener((parent, view, position, id) -> {
            Workout workout = workouts.get(position);
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Delete Workout")
                    .setMessage("Delete \"" + workout.getName() + "\"?")
                    .setPositiveButton("Delete", (dialog, which) -> deleteWorkout(workout))
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {

            @Override
            public boolean onQueryTextSubmit(String search) {
                searchText = search;
                loadWorkouts();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String search) {
                searchText = search;
                loadWorkouts();
                return true;
            }
        });


        lvWorkouts.setOnItemClickListener((parent, view, position, id) -> {
            Workout workout = workouts.get(position);
            Intent intent = new Intent(MainActivity.this, ChangeWorkout.class);
            intent.putExtra("WorkoutId", workout.getId());
            intent.putExtra("Name", workout.getName());
            intent.putExtra("Trainer", workout.getTrainer());
            intent.putExtra("Day", workout.getDay());
            intent.putExtra("Minutes", workout.getMinutes());

            startActivity(intent);

        });


        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadWorkouts();
    }

    void addWorkout() {
        String name = etName.getText().toString().trim();
        String trainer = etTrainer.getText().toString().trim();
        String dayText = etDay.getText().toString();
        String minutesText = etMinutes.getText().toString();

        if (name.isEmpty()) {
            etName.setError("This field is required");
            return;
        }
        if (trainer.isEmpty()) {
            etTrainer.setError("This field is required");
            return;
        }

        if (dayText.isEmpty()) {
            etDay.setError("This field is required");
            return;
        }

        int day = Integer.parseInt(dayText);

        if (day < 1 || day > 7) {
            etDay.setError("Day must be between 1 and 7");
            return;
        }
        if (minutesText.isEmpty()) {
            etMinutes.setError("This field is required");
            return;
        }

        int minutes = Integer.parseInt(minutesText);

        if (minutes < 1) {
            etMinutes.setError("Minutes must be a positive number");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("trainer", trainer);
        data.put("day", day);
        data.put("minutes", minutes);

        tvStatus.setText("adding...");
        db.collection("users").document(uid).collection("workouts").add(data)
                .addOnSuccessListener(ref -> {
                    etName.setText("");
                    etTrainer.setText("");
                    etDay.setText("");
                    etMinutes.setText("");
                    loadWorkouts();
                })
                .addOnFailureListener(e -> tvStatus.setText("add failed: " + e.getMessage()));
    }

    void loadWorkouts() {
        tvStatus.setText("loading...");


        db.collection("users").document(uid).collection("workouts").get()
                .addOnSuccessListener(result -> {
                    workouts.clear();

                    List<DocumentSnapshot> docs = result.getDocuments();
                    for (int i = 0; i < docs.size(); i++) {
                        if (searchText != null && !docs.get(i).getString("name").contains(searchText)) {
                            continue;
                        }
                        DocumentSnapshot doc = docs.get(i);
                        String name = doc.getString("name");
                        if (name == null) name = doc.getString("Name");

                        String trainer = doc.getString("trainer");
                        if (trainer == null) trainer = doc.getString("Trainer");

                        Long dayLong = doc.getLong("day");
                        if (dayLong == null) dayLong = doc.getLong("Day");

                        Long minutesLong = doc.getLong("minutes");
                        if (minutesLong == null) minutesLong = doc.getLong("Minutes");

                        int minutes = minutesLong != null ? minutesLong.intValue() : 0;
                        int day = dayLong != null ? dayLong.intValue() : 0;

                        Workout workout = new Workout(name, trainer, day, minutes);
                        workout.setId(doc.getId());
                        workouts.add(workout);
                    }
                    adapter.notifyDataSetChanged();
                    tvStatus.setText(" loaded: " + workouts.size());
                })
                .addOnFailureListener(e -> tvStatus.setText(" loading failed: " + e.getMessage()));
    }

    void deleteWorkout(Workout workout) {
        db.collection("users").document(uid).collection("workouts").document(workout.getId()).delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(MainActivity.this, "נמחק", Toast.LENGTH_SHORT).show();
                    loadWorkouts();
                })
                .addOnFailureListener(e -> tvStatus.setText("deletion failed: " + e.getMessage()));
    }
}