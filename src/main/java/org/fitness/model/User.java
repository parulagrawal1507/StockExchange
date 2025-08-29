package org.fitness.model;

import org.fitness.enums.WorkoutType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    private final String id;
    private String name;
    private String email;
    private String phone;
    private List<Booking> bookingHistory;
    private List<WorkoutType> preferences;

    public User(String name, String email, String phone) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.bookingHistory = new ArrayList<>();
        this.preferences = new ArrayList<>();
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

    public List<Booking> getBookingHistory() {
        return new ArrayList<>(bookingHistory);
    }

    public void addBooking(Booking booking) {
        this.bookingHistory.add(booking);
    }

    public List<WorkoutType> getPreferences() {
        return new ArrayList<>(preferences);
    }

    public void addPreference(WorkoutType type) {
        if (!preferences.contains(type)) {
            preferences.add(type);
        }
    }

    public void removePreference(WorkoutType type) {
        preferences.remove(type);
    }
} 