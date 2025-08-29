package org.fitness.repository.impl;

import org.fitness.model.Center;
import org.fitness.repository.CenterRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCenterRepository implements CenterRepository {
    private final ConcurrentHashMap<String, Center> centers = new ConcurrentHashMap<>();

    @Override
    public void save(Center center) {
        centers.put(center.getId(), center);
    }

    @Override
    public Center findById(String id) {
        return centers.get(id);
    }

    @Override
    public List<Center> findAll() {
        return new ArrayList<>(centers.values());
    }

    @Override
    public Center findByName(String name) {
        return centers.values().stream()
                .filter(center -> center.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }
} 