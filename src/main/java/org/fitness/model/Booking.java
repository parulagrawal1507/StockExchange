package org.fitness.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Booking {
    private final String id;
    private final User user;
    private final WorkoutSlot slot;
    private final LocalDateTime bookingTime;
    private BookingStatus status;

    public Booking(User user, WorkoutSlot slot) {
        this.id = UUID.randomUUID().toString();
        this.user = user;
        this.slot = slot;
        this.bookingTime = LocalDateTime.now();
        this.status = BookingStatus.CONFIRMED;
    }

    public String getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public WorkoutSlot getSlot() {
        return slot;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public enum BookingStatus {
        CONFIRMED,
        CANCELLED,
        COMPLETED
    }
} 