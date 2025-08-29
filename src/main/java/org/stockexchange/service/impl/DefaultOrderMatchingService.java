package org.stockexchange.service.impl;

import org.stockexchange.model.Order;
import org.stockexchange.enums.OrderStatus;
import org.stockexchange.enums.OrderType;
import org.stockexchange.repository.OrderBook;
import org.stockexchange.repository.OrderRepository;
import org.stockexchange.service.OrderMatchingService;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;
import java.util.concurrent.locks.ReentrantLock;

public class DefaultOrderMatchingService implements OrderMatchingService {
    private static final Logger logger = Logger.getLogger(DefaultOrderMatchingService.class.getName());
    private final OrderRepository orderRepository;
    private final OrderBook orderBook;
    private final ReentrantLock matchingLock = new ReentrantLock();

    public DefaultOrderMatchingService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
        this.orderBook = new OrderBook();
    }

    @Override
    public boolean matchOrder(Order order) {
        if (order == null || order.getStatus() != OrderStatus.PENDING) {
            return false;
        }

        try {
            matchingLock.lock();
            logger.info(String.format("Processing %s order: %d shares @ $%.2f [ID: %s]", 
                order.getType(), order.getQuantity(), order.getPrice(), order.getId()));

            List<Order> matchingOrders = orderBook.findMatchingOrders(order);
            if (matchingOrders.isEmpty()) {
                orderBook.addOrder(order);
                logger.info(String.format("No matching orders found - adding to order book: %s", order.getId()));
                return false;
            }

            logger.info(String.format("Found %d potential matching orders for %s", 
                matchingOrders.size(), order.getId()));
            return executeMatching(order, matchingOrders);
        } finally {
            matchingLock.unlock();
        }
    }

    private List<Order> findMatchingOrders(Order order) {
        OrderType counterOrderType = (order.getType() == OrderType.BUY) ? OrderType.SELL : OrderType.BUY;
        List<Order> potentialMatches = orderRepository.findByStockIdAndTypeAndStatus(
            order.getStockId(), 
            counterOrderType, 
            OrderStatus.PENDING
        );

        // Sort by price (ascending for sell orders, descending for buy orders)
        Comparator<Order> priceComparator = (order.getType() == OrderType.BUY) 
            ? Comparator.comparing(Order::getPrice)  // For buy orders, want lowest sell price first
            : Comparator.comparing(Order::getPrice).reversed();  // For sell orders, want highest buy price first

        potentialMatches.sort(priceComparator);
        
        return potentialMatches.stream()
            .filter(matchingOrder -> isPriceCompatible(order, matchingOrder))
            .toList();
    }

    private boolean isPriceCompatible(Order order, Order matchingOrder) {
        if (order.getType() == OrderType.BUY) {
            return order.getPrice() >= matchingOrder.getPrice();
        } else {
            return order.getPrice() <= matchingOrder.getPrice();
        }
    }

    private boolean executeMatching(Order order, List<Order> matchingOrders) {
        int remainingQuantity = order.getQuantity();
        int originalQuantity = order.getQuantity();
        
        for (Order matchingOrder : matchingOrders) {
            if (remainingQuantity <= 0) break;
            if (matchingOrder.getStatus() != OrderStatus.PENDING) continue;

            int matchQuantity = Math.min(remainingQuantity, matchingOrder.getQuantity());
            double executionPrice = matchingOrder.getPrice(); // Price improvement for buyer
            
            logger.info(String.format("Matching %d shares @ $%.2f between orders %s and %s", 
                matchQuantity, executionPrice, order.getId(), matchingOrder.getId()));

            // Update quantities
            remainingQuantity -= matchQuantity;
            matchingOrder.setQuantity(matchingOrder.getQuantity() - matchQuantity);
            order.setQuantity(remainingQuantity);

            // Update status if fully filled
            if (matchingOrder.getQuantity() == 0) {
                matchingOrder.setStatus(OrderStatus.COMPLETED);
                orderBook.removeOrder(matchingOrder);
                logger.info(String.format("Order fully filled and completed: %s", matchingOrder.getId()));
            } else {
                logger.info(String.format("Order partially filled (%d shares remaining): %s", 
                    matchingOrder.getQuantity(), matchingOrder.getId()));
            }

            // Save the updated matching order
            orderRepository.save(matchingOrder);
        }

        // Update status of original order if fully filled
        if (remainingQuantity == 0) {
            order.setStatus(OrderStatus.COMPLETED);
            logger.info(String.format("Order fully filled and completed: %s", order.getId()));
        } else if (remainingQuantity < originalQuantity) {
            logger.info(String.format("Order partially filled (%d shares remaining): %s", 
                remainingQuantity, order.getId()));
            orderBook.addOrder(order);
        }

        // Save the updated original order
        orderRepository.save(order);

        return remainingQuantity < originalQuantity; // Return true if at least partial match
    }

    public void cancelOrder(Order order) {
        try {
            matchingLock.lock();
            if (order.getStatus() == OrderStatus.PENDING) {
                order.setStatus(OrderStatus.CANCELLED);
                orderBook.removeOrder(order);
                orderRepository.save(order);
                logger.info(String.format("Order cancelled: %s", order.getId()));
            }
        } finally {
            matchingLock.unlock();
        }
    }

    public void modifyOrder(Order order, double newPrice, int newQuantity) {
        try {
            matchingLock.lock();
            if (order.getStatus() != OrderStatus.PENDING) {
                throw new IllegalStateException("Can only modify pending orders");
            }
            
            logger.info(String.format("Modifying order %s: %d shares @ $%.2f -> %d shares @ $%.2f", 
                order.getId(), order.getQuantity(), order.getPrice(), newQuantity, newPrice));

            // Remove old order
            orderBook.removeOrder(order);
            
            // Create new order with updated details
            Order newOrder = new Order(
                order.getUserId(),
                order.getStockId(),
                order.getType(),
                newQuantity,
                newPrice
            );
            
            // Try matching the new order
            if (!matchOrder(newOrder)) {
                logger.info(String.format("Modified order added to book: %s", newOrder.getId()));
            }
        } finally {
            matchingLock.unlock();
        }
    }
} 