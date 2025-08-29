package org.stockexchange.repository.impl;

import org.stockexchange.model.User;
import org.stockexchange.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserRepository implements UserRepository {
    private final Map<UUID, User> storage = new ConcurrentHashMap<>();
    private final Map<String, User> nameToUser = new ConcurrentHashMap<>();

    @Override
    public User save(User user) {
        storage.put(user.getId(), user);
        nameToUser.put(user.getName(), user);
        return user;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(UUID id) {
        User user = storage.remove(id);
        if (user != null) {
            nameToUser.remove(user.getName());
        }
    }

    @Override
    public boolean exists(UUID id) {
        return storage.containsKey(id);
    }

    @Override
    public Optional<User> findByName(String name) {
        return Optional.ofNullable(nameToUser.get(name));
    }
} 