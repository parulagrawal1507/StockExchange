package org.fitness.service.impl;

import org.fitness.model.Center;
import org.fitness.model.WorkoutSlot;
import org.fitness.enums.WorkoutType;
import org.fitness.service.CenterService;
import org.fitness.repository.CenterRepository;
import org.fitness.repository.WorkoutSlotRepository;
import org.fitness.repository.impl.InMemoryCenterRepository;
import org.fitness.repository.impl.InMemoryWorkoutSlotRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class CenterServiceImpl implements CenterService {
    private final CenterRepository centerRepository;
    private final WorkoutSlotRepository slotRepository;

    public CenterServiceImpl() {
        this.centerRepository = new InMemoryCenterRepository();
        this.slotRepository = new InMemoryWorkoutSlotRepository();
    }

    public CenterServiceImpl(CenterRepository centerRepository, WorkoutSlotRepository slotRepository) {
        this.centerRepository = centerRepository;
        this.slotRepository = slotRepository;
    }

    @Override
    public Center createCenter(String name, String address, LocalTime openingTime, 
                             LocalTime closingTime, int seatsPerSlot) {
        Center center = new Center(name, address, openingTime, closingTime, seatsPerSlot);
        centerRepository.save(center);
        return center;
    }

    @Override
    public void addWorkoutType(Center center, WorkoutType type) {
        center.addWorkoutType(type);
        centerRepository.save(center);
    }

    @Override
    public void createWorkoutSlot(Center center, WorkoutType type, LocalDate date, 
                                LocalTime startTime, LocalTime endTime) {
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot create slots for past dates");
        }
        
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Can only create slots for today");
        }

        WorkoutSlot slot = new WorkoutSlot(center, type, date, startTime, endTime);
        center.addSlot(slot);
        centerRepository.save(center);
        slotRepository.save(slot);
    }

    @Override
    public List<Center> getAllCenters() {
        return centerRepository.findAll();
    }

    @Override
    public Center getCenterById(String id) {
        return centerRepository.findById(id);
    }

    @Override
    public List<Center> getCentersByWorkoutType(WorkoutType type) {
        return centerRepository.findAll().stream()
            .filter(center -> center.getAvailableWorkouts().contains(type))
            .toList();
    }

    public WorkoutSlotRepository getSlotRepository() {
        return slotRepository;
    }
} 