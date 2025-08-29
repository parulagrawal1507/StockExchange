package org.fitness.model;

import org.fitness.enums.WorkoutType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WorkoutSlot {
    private final String id;
    private final Center center;
    private final WorkoutType workoutType;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int totalSeats;
    private List<Booking> bookings;
    private List<User> interestedUsers;

    public WorkoutSlot(Center center, WorkoutType workoutType, LocalDate date, 
                      LocalTime startTime, LocalTime endTime) {
        this.id = UUID.randomUUID().toString();
        this.center = center;
        this.workoutType = workoutType;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalSeats = center.getSeatsPerSlot();
        this.bookings = new ArrayList<>();
        this.interestedUsers = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public Center getCenter() {
        return center;
    }

    public WorkoutType getWorkoutType() {
        return workoutType;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getAvailableSeats() {
        return totalSeats - bookings.size();
    }

    public List<Booking> getBookings() {
        return new ArrayList<>(bookings);
    }

    public boolean isAvailable() {
        return getAvailableSeats() > 0;
    }

    public void addBooking(Booking booking) {
        if (isAvailable()) {
            bookings.add(booking);
        } else {
            throw new IllegalStateException("No seats available in this slot");
        }
    }

    public void removeBooking(Booking booking) {
        bookings.remove(booking);
        notifyInterestedUsers();
    }

    public List<User> getInterestedUsers() {
        return new ArrayList<>(interestedUsers);
    }

    public void addInterestedUser(User user) {
        if (!isAvailable() && !interestedUsers.contains(user)) {
            interestedUsers.add(user);
        }
    }

    public void removeInterestedUser(User user) {
        interestedUsers.remove(user);
    }

    private void notifyInterestedUsers() {
        if (isAvailable() && !interestedUsers.isEmpty()) {
            // Notify all interested users that a seat is available
            for (User user : interestedUsers) {
                // TODO: Implement notification system
                System.out.println("Notifying user " + user.getName() + 
                    " that a seat is available in " + workoutType + 
                    " class at " + center.getName() + 
                    " on " + date + " from " + startTime + " to " + endTime);
            }
        }
    }
} 