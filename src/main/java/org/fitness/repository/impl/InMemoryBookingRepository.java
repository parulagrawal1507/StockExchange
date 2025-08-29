package org.fitness.repository.impl;

import org.fitness.model.Booking;
import org.fitness.repository.BookingRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryBookingRepository implements BookingRepository {
    private final ConcurrentHashMap<String, Booking> bookings = new ConcurrentHashMap<>();

    @Override
    public void save(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    @Override
    public Booking findById(String id) {
        return bookings.get(id);
    }

    @Override
    public List<Booking> findAll() {
        return new ArrayList<>(bookings.values());
    }

    @Override
    public List<Booking> findByUserId(String userId) {
        return bookings.values().stream()
                .filter(booking -> booking.getUser().getId().equals(userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Booking> findBySlotId(String slotId) {
        return bookings.values().stream()
                .filter(booking -> booking.getSlot().getId().equals(slotId))
                .collect(Collectors.toList());
    }

    @Override
    public void delete(String id) {
        bookings.remove(id);
    }
} 