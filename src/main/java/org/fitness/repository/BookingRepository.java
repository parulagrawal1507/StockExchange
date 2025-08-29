package org.fitness.repository;

import org.fitness.model.Booking;
import java.util.List;

public interface BookingRepository {
    void save(Booking booking);
    Booking findById(String id);
    List<Booking> findAll();
    List<Booking> findByUserId(String userId);
    List<Booking> findBySlotId(String slotId);
    void delete(String id);
} 