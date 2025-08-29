package org.fitness.repository.impl;

import org.fitness.model.Booking;
import org.fitness.model.User;
import org.fitness.model.WorkoutSlot;
import org.fitness.repository.WorkoutSlotRepository;
import org.fitness.repository.BookingRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class InMemoryWorkoutSlotRepository implements WorkoutSlotRepository {
    private final ConcurrentHashMap<String, WorkoutSlot> slots = new ConcurrentHashMap<>();
    // Lock map for slot-level concurrency
    private final ConcurrentHashMap<String, ReentrantLock> slotLocks = new ConcurrentHashMap<>();

    @Override
    public void save(WorkoutSlot slot) {
        slots.put(slot.getId(), slot);
    }

    @Override
    public WorkoutSlot findById(String id) {
        return slots.get(id);
    }

    @Override
    public List<WorkoutSlot> findAll() {
        return new ArrayList<>(slots.values());
    }

    @Override
    public List<WorkoutSlot> findByDate(LocalDate date) {
        return slots.values().stream()
                .filter(slot -> slot.getDate().equals(date))
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkoutSlot> findByCenterId(String centerId) {
        return slots.values().stream()
                .filter(slot -> slot.getCenter().getId().equals(centerId))
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkoutSlot> findByTypeAndDate(String centerId, String type, LocalDate date) {
        return slots.values().stream()
                .filter(slot -> slot.getCenter().getId().equals(centerId))
                .filter(slot -> slot.getWorkoutType().name().equalsIgnoreCase(type))
                .filter(slot -> slot.getDate().equals(date))
                .collect(Collectors.toList());
    }

    // Atomic booking with locking
    public Booking bookSlotAtomically(User user, WorkoutSlot slot, BookingRepository bookingRepository) {
        ReentrantLock lock = slotLocks.computeIfAbsent(slot.getId(), k -> new ReentrantLock());
        lock.lock();
        try {
            if (!slot.isAvailable()) {
                throw new IllegalStateException("No seats available for this slot");
            }
            Booking booking = new Booking(user, slot);
            slot.addBooking(booking);
            bookingRepository.save(booking);
            save(slot);
            return booking;
        } finally {
            lock.unlock();
        }
    }

    // Atomic cancellation with locking
    public void cancelBookingAtomically(Booking booking, BookingRepository bookingRepository) {
        WorkoutSlot slot = booking.getSlot();
        ReentrantLock lock = slotLocks.computeIfAbsent(slot.getId(), k -> new ReentrantLock());
        lock.lock();
        try {
            if (slot.getDate().isBefore(java.time.LocalDate.now())) {
                throw new IllegalStateException("Cannot cancel past bookings");
            }
            slot.removeBooking(booking);
            bookingRepository.delete(booking.getId());
            save(slot);
        } finally {
            lock.unlock();
        }
    }
} 