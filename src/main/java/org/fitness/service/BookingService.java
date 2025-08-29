package org.fitness.service;

import org.fitness.model.Booking;
import org.fitness.model.User;
import org.fitness.model.WorkoutSlot;
import org.fitness.enums.WorkoutType;
import java.time.LocalDate;
import java.util.List;

public interface BookingService {
    Booking bookSlot(User user, WorkoutSlot slot);
    
    void cancelBooking(Booking booking);
    
    void addToWaitlist(User user, WorkoutSlot slot);
    
    List<WorkoutSlot> getAvailableSlots(LocalDate date, WorkoutType type);
    
    List<WorkoutSlot> getAvailableSlotsByCenter(LocalDate date, WorkoutType type, String centerName);
    
    List<Booking> getUserBookings(User user);
    
    List<Booking> getCenterBookings(String centerId, LocalDate date);
} 