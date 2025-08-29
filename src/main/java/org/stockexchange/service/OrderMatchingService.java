package org.stockexchange.service;

import org.stockexchange.model.Order;

public interface OrderMatchingService {
    /**
     * Attempts to match the given order with existing counter orders
     * @param order The order to match
     * @return true if matching was successful (partial or complete), false otherwise
     */
    boolean matchOrder(Order order);
} 