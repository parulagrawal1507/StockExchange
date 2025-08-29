package org.stockexchange.repository.impl;

import org.stockexchange.model.Order;
import org.stockexchange.repository.OrderRepository;
import org.stockexchange.enums.OrderStatus;
import org.stockexchange.enums.OrderType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryOrderRepository implements OrderRepository {
    private final Map<UUID, Order> storage = new ConcurrentHashMap<>();

    @Override
    public Order save(Order order) {
        storage.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(storage.values());
        }

    @Override
    public void deleteById(UUID id) {
        storage.remove(id);
    }

    @Override
    public boolean exists(UUID id) {
        return storage.containsKey(id);
    }

    @Override
    public List<Order> findByUserIdAndStatus(UUID userId, OrderStatus status) {
        return storage.values().stream()
                .filter(order -> order.getUserId().equals(userId) && order.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> findByStockIdAndType(UUID stockId, OrderType type) {
        return storage.values().stream()
                .filter(order -> order.getStockId().equals(stockId) && order.getType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> findByStockIdAndTypeAndStatus(UUID stockId, OrderType type, OrderStatus status) {
        return storage.values().stream()
                .filter(order -> order.getStockId().equals(stockId) && 
                        order.getType() == type && 
                        order.getStatus() == status)
                .collect(Collectors.toList());
    }
} 