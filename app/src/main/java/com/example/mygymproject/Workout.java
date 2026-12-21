package com.example.mygymproject;

public class Workout {

    private String id;
    private String name;
    private String trainer;
    private int day;
    private int minutes;

    public Workout(String name, String trainer, int day, int minutes) {
        this.name = name;
        this.trainer = trainer;
        this.day = day;
        this.minutes = minutes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }


    public String getTrainer() {
        return trainer;
    }

    public void setTrainer(String trainer) {
        this.trainer = trainer;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

}
