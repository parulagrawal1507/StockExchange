package org.fitness.repository;

import org.fitness.model.WorkoutSlot;
import java.time.LocalDate;
import java.util.List;

public interface WorkoutSlotRepository {
    void save(WorkoutSlot slot);
    WorkoutSlot findById(String id);
    List<WorkoutSlot> findAll();
    List<WorkoutSlot> findByDate(LocalDate date);
    List<WorkoutSlot> findByCenterId(String centerId);
    List<WorkoutSlot> findByTypeAndDate(String centerId, String type, LocalDate date);
} 