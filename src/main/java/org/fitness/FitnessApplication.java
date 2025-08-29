package org.fitness;

import org.fitness.enums.WorkoutType;
import org.fitness.model.*;
import org.fitness.repository.impl.InMemoryCenterRepository;
import org.fitness.repository.impl.InMemoryWorkoutSlotRepository;
import org.fitness.repository.impl.InMemoryBookingRepository;
import org.fitness.repository.CenterRepository;
import org.fitness.repository.WorkoutSlotRepository;
import org.fitness.repository.BookingRepository;
import org.fitness.service.CenterService;
import org.fitness.service.BookingService;
import org.fitness.service.impl.CenterServiceImpl;
import org.fitness.service.impl.BookingServiceImpl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class FitnessApplication {
    public static void main(String[] args) {
        // Instantiate repositories
        CenterRepository centerRepository = new InMemoryCenterRepository();
        WorkoutSlotRepository slotRepository = new InMemoryWorkoutSlotRepository();
        BookingRepository bookingRepository = new InMemoryBookingRepository();

        // Initialize services with shared repositories
        CenterService centerService = new CenterServiceImpl(centerRepository, slotRepository);
        BookingService bookingService = new BookingServiceImpl(bookingRepository, slotRepository);

        // Create users
        User alice = new User("Alice", "alice@email.com", "1234567890");
        User bob = new User("Bob", "bob@email.com", "2345678901");
        User charlie = new User("Charlie", "charlie@email.com", "3456789012");

        // Create fitness centers
        Center fitnessFirst = centerService.createCenter(
            "Fitness First", 
            "123 Main St", 
            LocalTime.of(6, 0), 
            LocalTime.of(22, 0), 
            20
        );

        Center goldsGym = centerService.createCenter(
            "Gold's Gym", 
            "456 Oak St", 
            LocalTime.of(5, 0), 
            LocalTime.of(23, 0), 
            15
        );

        // Add workout types to centers
        centerService.addWorkoutType(fitnessFirst, WorkoutType.YOGA);
        centerService.addWorkoutType(fitnessFirst, WorkoutType.CARDIO);
        centerService.addWorkoutType(goldsGym, WorkoutType.WEIGHT_TRAINING);
        centerService.addWorkoutType(goldsGym, WorkoutType.CARDIO);

        // Create workout slots for today
        LocalDate today = LocalDate.now();
        
        // Fitness First slots
        centerService.createWorkoutSlot(
            fitnessFirst, 
            WorkoutType.YOGA, 
            today, 
            LocalTime.of(7, 0), 
            LocalTime.of(8, 0)
        );

        centerService.createWorkoutSlot(
            fitnessFirst, 
            WorkoutType.CARDIO, 
            today, 
            LocalTime.of(9, 0), 
            LocalTime.of(10, 0)
        );

        // Gold's Gym slots
        centerService.createWorkoutSlot(
            goldsGym, 
            WorkoutType.WEIGHT_TRAINING, 
            today, 
            LocalTime.of(8, 0), 
            LocalTime.of(9, 0)
        );

        centerService.createWorkoutSlot(
            goldsGym, 
            WorkoutType.CARDIO, 
            today, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0)
        );

        // Test booking functionality
        System.out.println("\n=== Testing Booking System ===");

        // Get available slots
        List<WorkoutSlot> availableYogaSlots = bookingService.getAvailableSlots(today, WorkoutType.YOGA);
        System.out.println("\nAvailable Yoga Slots:");
        availableYogaSlots.forEach(slot -> 
            System.out.println("- " + slot.getCenter().getName() + " at " + slot.getStartTime()));

        // Book slots
        try {
            Booking aliceYoga = bookingService.bookSlot(alice, availableYogaSlots.get(0));
            System.out.println("\nAlice booked Yoga class at " + aliceYoga.getSlot().getStartTime());

            // Try to book the same slot
            try {
                bookingService.bookSlot(bob, availableYogaSlots.get(0));
            } catch (IllegalStateException e) {
                System.out.println("Bob couldn't book the same slot: " + e.getMessage());
            }

            // Book a different slot
            List<WorkoutSlot> availableCardioSlots = bookingService.getAvailableSlots(today, WorkoutType.CARDIO);
            Booking bobCardio = bookingService.bookSlot(bob, availableCardioSlots.get(0));
            System.out.println("Bob booked Cardio class at " + bobCardio.getSlot().getStartTime());

            // View user bookings
            System.out.println("\nAlice's Bookings:");
            bookingService.getUserBookings(alice).forEach(booking ->
                System.out.println("- " + booking.getSlot().getWorkoutType() + " at " + 
                                 booking.getSlot().getCenter().getName()));

            // Cancel a booking
            bookingService.cancelBooking(aliceYoga);
            System.out.println("\nAlice cancelled her Yoga booking");

            // Try to book the cancelled slot
            Booking charlieYoga = bookingService.bookSlot(charlie, availableYogaSlots.get(0));
            System.out.println("Charlie booked the cancelled Yoga slot");

            // Add to waitlist
            List<WorkoutSlot> fullSlots = bookingService.getAvailableSlotsByCenter(today, WorkoutType.CARDIO, "Gold's Gym");
            if (!fullSlots.isEmpty()) {
                bookingService.addToWaitlist(alice, fullSlots.get(0));
                System.out.println("\nAlice added to waitlist for Cardio at Gold's Gym");
            }

        } catch (Exception e) {
            System.out.println("Error during booking: " + e.getMessage());
        }

        // View center bookings
        System.out.println("\nToday's Bookings at Fitness First:");
        bookingService.getCenterBookings(fitnessFirst.getId(), today).forEach(booking ->
            System.out.println("- " + booking.getUser().getName() + " booked " + 
                             booking.getSlot().getWorkoutType() + " at " + 
                             booking.getSlot().getStartTime()));
    }
} 