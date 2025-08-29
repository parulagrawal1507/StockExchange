package org.fitness.repository;

import org.fitness.model.Center;
import java.util.List;

public interface CenterRepository {
    void save(Center center);
    Center findById(String id);
    List<Center> findAll();
    Center findByName(String name);
} 