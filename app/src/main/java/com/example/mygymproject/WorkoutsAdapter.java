package com.example.mygymproject;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;

public class WorkoutsAdapter extends ArrayAdapter<Workout> {

    public WorkoutsAdapter(Context context, ArrayList<Workout> workouts) {
        super(context, 0, workouts);
    }



    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.row_workout, parent, false);
        }

        Workout workout = getItem(position);

        TextView tvRowName = convertView.findViewById(R.id.tvRowName);
        TextView tvRowTrainer = convertView.findViewById(R.id.tvRowTrainer);
        TextView tvRowDay = convertView.findViewById(R.id.tvRowDay);
        TextView tvRowMinutes = convertView.findViewById(R.id.tvRowMinutes);

        tvRowName.setText(workout.getName());
        tvRowTrainer.setText(workout.getTrainer());
        String day = "";
        switch (workout.getDay()) {
            case 1:
                day = "Sunday";
                break;
            case 2:
                day = "Monday";
                break;
            case 3:
                day = "Tuesday";
                break;
                case 4:
                day = "Wednesday";
                break;
            case 5:
                day = "Thursday";
                break;
            case 6:
                day = "Friday";
                break;
            case 7:
                day = "Saturday";
                break;
            default:
                day = "";
                break;

        }
        tvRowDay.setText(day);
        tvRowTrainer.setText(workout.getTrainer());
        tvRowMinutes.setText(workout.getMinutes() + "min");
        Log.d("WorkoutsAdapter", "getView: " + workout.getName());
        return convertView;
    }
}