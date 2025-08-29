package org.stockexchange.repository;

import org.stockexchange.model.Order;
import org.stockexchange.enums.OrderType;
import org.stockexchange.enums.OrderStatus;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDateTime;

public class OrderBook {
    // Thread-safe maps to store orders by stock
    private final Map<UUID, ConcurrentSkipListMap<Double, List<Order>>> buyOrders;
    private final Map<UUID, ConcurrentSkipListMap<Double, List<Order>>> sellOrders;

    public OrderBook() {
        this.buyOrders = new ConcurrentHashMap<>();
        this.sellOrders = new ConcurrentHashMap<>();
    }

    public void addOrder(Order order) {
        Map<UUID, ConcurrentSkipListMap<Double, List<Order>>> orders = 
            order.getType() == OrderType.BUY ? buyOrders : sellOrders;

        orders.computeIfAbsent(order.getStockId(), k -> new ConcurrentSkipListMap<>());
        ConcurrentSkipListMap<Double, List<Order>> priceMap = orders.get(order.getStockId());
        
        priceMap.computeIfAbsent(order.getPrice(), k -> new ArrayList<>())
               .add(order);
    }

    public void removeOrder(Order order) {
        Map<UUID, ConcurrentSkipListMap<Double, List<Order>>> orders = 
            order.getType() == OrderType.BUY ? buyOrders : sellOrders;

        ConcurrentSkipListMap<Double, List<Order>> priceMap = orders.get(order.getStockId());
        if (priceMap != null) {
            List<Order> ordersAtPrice = priceMap.get(order.getPrice());
            if (ordersAtPrice != null) {
                ordersAtPrice.remove(order);
                if (ordersAtPrice.isEmpty()) {
                    priceMap.remove(order.getPrice());
                }
            }
        }
    }

    public List<Order> findMatchingOrders(Order order) {
        List<Order> matches = new ArrayList<>();
        Map<UUID, ConcurrentSkipListMap<Double, List<Order>>> counterOrders = 
            order.getType() == OrderType.BUY ? sellOrders : buyOrders;

        ConcurrentSkipListMap<Double, List<Order>> priceMap = counterOrders.get(order.getStockId());
        if (priceMap == null) return matches;

        // For buy orders, we want sell orders with price <= buy price
        // For sell orders, we want buy orders with price >= sell price
        if (order.getType() == OrderType.BUY) {
            priceMap.headMap(order.getPrice() + 0.01).forEach((price, orders) -> 
                matches.addAll(orders));
        } else {
            priceMap.tailMap(order.getPrice()).forEach((price, orders) -> 
                matches.addAll(orders));
        }

        return matches;
    }

    public void removeExpiredOrders(LocalDateTime now) {
        removeExpiredOrders(buyOrders, now);
        removeExpiredOrders(sellOrders, now);
    }

    private void removeExpiredOrders(Map<UUID, ConcurrentSkipListMap<Double, List<Order>>> orders, LocalDateTime now) {
        orders.values().forEach(priceMap -> 
            priceMap.values().forEach(orderList -> {
                orderList.removeIf(order -> 
                    order.getCreatedAt().plusHours(24).isBefore(now) && 
                    order.getStatus() == OrderStatus.PENDING
                );
            })
        );
    }
} 