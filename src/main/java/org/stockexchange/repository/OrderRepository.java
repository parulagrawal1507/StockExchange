package org.stockexchange.repository;

import org.stockexchange.model.Order;
import org.stockexchange.enums.OrderStatus;
import org.stockexchange.enums.OrderType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    List<Order> findAll();
    void deleteById(UUID id);
    boolean exists(UUID id);
    List<Order> findByUserIdAndStatus(UUID userId, OrderStatus status);
    List<Order> findByStockIdAndType(UUID stockId, OrderType type);
    List<Order> findByStockIdAndTypeAndStatus(UUID stockId, OrderType type, OrderStatus status);
} 