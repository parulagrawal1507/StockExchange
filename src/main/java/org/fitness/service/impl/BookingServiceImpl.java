package org.fitness.service.impl;

import org.fitness.model.Booking;
import org.fitness.model.User;
import org.fitness.model.WorkoutSlot;
import org.fitness.enums.WorkoutType;
import org.fitness.service.BookingService;
import org.fitness.repository.BookingRepository;
import org.fitness.repository.WorkoutSlotRepository;
import org.fitness.repository.impl.InMemoryBookingRepository;
import org.fitness.repository.impl.InMemoryWorkoutSlotRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final WorkoutSlotRepository slotRepository;
    private final ConcurrentHashMap<String, ReentrantLock> slotLocks = new ConcurrentHashMap<>();

    public BookingServiceImpl() {
        this.bookingRepository = new InMemoryBookingRepository();
        this.slotRepository = new InMemoryWorkoutSlotRepository();
    }

    public BookingServiceImpl(BookingRepository bookingRepository, WorkoutSlotRepository slotRepository) {
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
    }

    @Override
    public Booking bookSlot(User user, WorkoutSlot slot) {
        if (!(slotRepository instanceof org.fitness.repository.impl.InMemoryWorkoutSlotRepository repo)) {
            throw new UnsupportedOperationException("Atomic booking only supported for InMemoryWorkoutSlotRepository");
        }
        return repo.bookSlotAtomically(user, slot, bookingRepository);
    }

    @Override
    public void cancelBooking(Booking booking) {
        if (!(slotRepository instanceof org.fitness.repository.impl.InMemoryWorkoutSlotRepository repo)) {
            throw new UnsupportedOperationException("Atomic cancellation only supported for InMemoryWorkoutSlotRepository");
        }
        repo.cancelBookingAtomically(booking, bookingRepository);
    }

    @Override
    public void addToWaitlist(User user, WorkoutSlot slot) {
        if (slot.getDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Cannot add to waitlist for past slots");
        }
        slot.addInterestedUser(user);
        slotRepository.save(slot);
    }

    @Override
    public List<WorkoutSlot> getAvailableSlots(LocalDate date, WorkoutType type) {
        return slotRepository.findAll().stream()
            .filter(slot -> slot.getDate().equals(date))
            .filter(slot -> slot.getWorkoutType() == type)
            .filter(WorkoutSlot::isAvailable)
            .collect(Collectors.toList());
    }

    @Override
    public List<WorkoutSlot> getAvailableSlotsByCenter(LocalDate date, WorkoutType type, String centerName) {
        return slotRepository.findAll().stream()
            .filter(slot -> slot.getDate().equals(date))
            .filter(slot -> slot.getWorkoutType() == type)
            .filter(slot -> slot.getCenter().getName().equals(centerName))
            .filter(WorkoutSlot::isAvailable)
            .collect(Collectors.toList());
    }

    @Override
    public List<Booking> getUserBookings(User user) {
        return bookingRepository.findByUserId(user.getId());
    }

    @Override
    public List<Booking> getCenterBookings(String centerId, LocalDate date) {
        return bookingRepository.findAll().stream()
            .filter(booking -> booking.getSlot().getCenter().getId().equals(centerId) &&
                             booking.getSlot().getDate().equals(date))
            .collect(Collectors.toList());
    }
} 