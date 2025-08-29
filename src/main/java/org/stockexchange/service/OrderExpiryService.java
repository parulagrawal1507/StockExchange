package org.stockexchange.service;

import org.stockexchange.repository.OrderBook;
import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class OrderExpiryService {
    private static final Logger logger = Logger.getLogger(OrderExpiryService.class.getName());
    private final OrderBook orderBook;
    private final ScheduledExecutorService scheduler;

    public OrderExpiryService(OrderBook orderBook) {
        this.orderBook = orderBook;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public void start() {
        // Run expiry check every hour
        scheduler.scheduleAtFixedRate(
            () -> {
                try {
                    logger.info("Running order expiry check...");
                    orderBook.removeExpiredOrders(LocalDateTime.now());
                } catch (Exception e) {
                    logger.severe("Error during order expiry check: " + e.getMessage());
                }
            },
            1, // initial delay
            1, // period
            TimeUnit.HOURS
        );
    }

    public void stop() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
} 