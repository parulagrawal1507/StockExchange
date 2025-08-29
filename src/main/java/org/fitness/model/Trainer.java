package org.fitness.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Trainer {
    private final String id;
    private String name;
    private String email;
    private String phone;
    private final List<String> specialties;
    private final List<WorkoutSlot> classes;

    public Trainer(String name, String email, String phone) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.specialties = new ArrayList<>();
        this.classes = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<String> getSpecialties() {
        return new ArrayList<>(specialties);
    }

    public void addSpecialty(String specialty) {
        if (!specialties.contains(specialty)) {
            specialties.add(specialty);
        }
    }

    public void removeSpecialty(String specialty) {
        specialties.remove(specialty);
    }

    public List<WorkoutSlot> getClasses() {
        return new ArrayList<>(classes);
    }

    public void addClass(WorkoutSlot workoutSlot) {
        if (!classes.contains(workoutSlot)) {
            classes.add(workoutSlot);
        }
    }

    public void removeClass(WorkoutSlot workoutSlot) {
        classes.remove(workoutSlot);
    }
} 