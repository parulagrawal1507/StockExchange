package org.fitness.filters;

import org.fitness.enums.WorkoutType;

import java.time.LocalDate;

public class WorkoutSlotFilter {
    private String centerId;
    private WorkoutType workoutType;
    private LocalDate date;

    public WorkoutSlotFilter(String centerId, WorkoutType workoutType, LocalDate date) {
        this.centerId = centerId;
        this.workoutType = workoutType;
        this.date = date;
    }

    public String getCenterId() {
        return centerId;
    }

    public WorkoutType getWorkoutType() {
        return workoutType;
    }

    public LocalDate getDate() {
        return date;
    }
} 