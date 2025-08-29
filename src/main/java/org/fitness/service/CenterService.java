package org.fitness.service;

import org.fitness.model.Center;
import org.fitness.enums.WorkoutType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface CenterService {
    Center createCenter(String name, String address, LocalTime openingTime, 
                       LocalTime closingTime, int seatsPerSlot);
    
    void addWorkoutType(Center center, WorkoutType type);
    
    void createWorkoutSlot(Center center, WorkoutType type, LocalDate date, 
                          LocalTime startTime, LocalTime endTime);
    
    List<Center> getAllCenters();
    
    Center getCenterById(String id);
    
    List<Center> getCentersByWorkoutType(WorkoutType type);
} 