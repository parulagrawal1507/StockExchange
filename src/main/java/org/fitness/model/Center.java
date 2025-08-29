package org.fitness.model;

import org.fitness.enums.WorkoutType;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Center {
    private final String id;
    private final String name;
    private final String address;
    private final LocalTime openingTime;
    private final LocalTime closingTime;
    private final int seatsPerSlot;
    private List<WorkoutType> availableWorkouts;
    private List<WorkoutSlot> slots;

    public Center(String name, String address, LocalTime openingTime, LocalTime closingTime, int seatsPerSlot) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.address = address;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.seatsPerSlot = seatsPerSlot;
        this.availableWorkouts = new ArrayList<>();
        this.slots = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public int getSeatsPerSlot() {
        return seatsPerSlot;
    }

    public List<WorkoutType> getAvailableWorkouts() {
        return new ArrayList<>(availableWorkouts);
    }

    public void addWorkoutType(WorkoutType type) {
        if (!availableWorkouts.contains(type)) {
            availableWorkouts.add(type);
        }
    }

    public void removeWorkoutType(WorkoutType type) {
        availableWorkouts.remove(type);
    }

    public List<WorkoutSlot> getSlots() {
        return new ArrayList<>(slots);
    }

    public void addSlot(WorkoutSlot slot) {
        if (isWithinOperatingHours(slot.getStartTime()) && 
            isWithinOperatingHours(slot.getEndTime())) {
            slots.add(slot);
        } else {
            throw new IllegalArgumentException("Slot time must be within center's operating hours");
        }
    }

    private boolean isWithinOperatingHours(LocalTime time) {
        return !time.isBefore(openingTime) && !time.isAfter(closingTime);
    }
} 