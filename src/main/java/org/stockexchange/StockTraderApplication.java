package org.stockexchange;

import org.stockexchange.model.Order;
import org.stockexchange.model.Stock;
import org.stockexchange.model.User;
import org.stockexchange.enums.OrderStatus;
import org.stockexchange.enums.OrderType;
import org.stockexchange.repository.OrderBook;
import org.stockexchange.repository.OrderRepository;
import org.stockexchange.repository.StockRepository;
import org.stockexchange.repository.UserRepository;
import org.stockexchange.repository.impl.InMemoryOrderRepository;
import org.stockexchange.repository.impl.InMemoryStockRepository;
import org.stockexchange.repository.impl.InMemoryUserRepository;
import org.stockexchange.service.OrderMatchingService;
import org.stockexchange.service.OrderExpiryService;
import org.stockexchange.service.impl.DefaultOrderMatchingService;

public class StockTraderApplication {
    public static void main(String[] args) {
        try {
            // Initialize repositories
            UserRepository userRepository = new InMemoryUserRepository();
            StockRepository stockRepository = new InMemoryStockRepository();
            OrderRepository orderRepository = new InMemoryOrderRepository();
            OrderBook orderBook = new OrderBook();
            OrderMatchingService orderMatchingService = new DefaultOrderMatchingService(orderRepository);
            
            // Initialize and start order expiry service
            OrderExpiryService expiryService = new OrderExpiryService(orderBook);
            expiryService.start();
            System.out.println("Started order expiry service - orders will expire after 24 hours");

            // Create users
            User alice = new User("Alice", 10000.0);
            User bob = new User("Bob", 10000.0);
            User charlie = new User("Charlie", 15000.0);
            userRepository.save(alice);
            userRepository.save(bob);
            userRepository.save(charlie);
            System.out.println("Users in system: " + userRepository.findAll().size());

            // Create stocks
            Stock appleStock = new Stock("AAPL", 150.0);
            Stock googleStock = new Stock("GOOGL", 2500.0);
            Stock amazonStock = new Stock("AMZN", 3300.0);
            stockRepository.save(appleStock);
            stockRepository.save(googleStock);
            stockRepository.save(amazonStock);
            System.out.println("Stocks in system: " + stockRepository.findAll().size());

            System.out.println("\n=== Testing Order Matching Scenarios ===");

            // Scenario 1: Simple match at same price
            System.out.println("\n1. Simple Match - Same Price");
            System.out.println("------------------------------");
            Order sellApple1 = new Order(bob.getId(), appleStock.getId(), OrderType.SELL, 5, 150.0);
            Order buyApple1 = new Order(alice.getId(), appleStock.getId(), OrderType.BUY, 5, 150.0);
            orderMatchingService.matchOrder(sellApple1);
            orderMatchingService.matchOrder(buyApple1);
            System.out.println("Scenario 1 completed\n");

            // Scenario 2: Price improvement
            System.out.println("\n2. Price Improvement");
            System.out.println("-------------------");
            Order sellApple2 = new Order(bob.getId(), appleStock.getId(), OrderType.SELL, 3, 149.0);
            Order buyApple2 = new Order(charlie.getId(), appleStock.getId(), OrderType.BUY, 3, 151.0);
            orderMatchingService.matchOrder(sellApple2);
            orderMatchingService.matchOrder(buyApple2);
            System.out.println("Scenario 2 completed\n");

            // Scenario 3: Partial fills
            System.out.println("\n3. Partial Fills");
            System.out.println("----------------");
            Order sellApple3 = new Order(bob.getId(), appleStock.getId(), OrderType.SELL, 10, 152.0);
            Order buyApple3a = new Order(alice.getId(), appleStock.getId(), OrderType.BUY, 4, 152.0);
            Order buyApple3b = new Order(charlie.getId(), appleStock.getId(), OrderType.BUY, 3, 152.0);
            orderMatchingService.matchOrder(sellApple3);
            orderMatchingService.matchOrder(buyApple3a);
            orderMatchingService.matchOrder(buyApple3b);
            System.out.println("Scenario 3 completed\n");

            // Scenario 4: Multiple price levels
            System.out.println("\n4. Multiple Price Levels");
            System.out.println("----------------------");
            Order sellGoogle1 = new Order(bob.getId(), googleStock.getId(), OrderType.SELL, 2, 2490.0);
            Order sellGoogle2 = new Order(alice.getId(), googleStock.getId(), OrderType.SELL, 1, 2495.0);
            Order buyGoogle = new Order(charlie.getId(), googleStock.getId(), OrderType.BUY, 3, 2500.0);
            orderMatchingService.matchOrder(sellGoogle1);
            orderMatchingService.matchOrder(sellGoogle2);
            orderMatchingService.matchOrder(buyGoogle);
            System.out.println("Scenario 4 completed\n");

            // Print final state
            System.out.println("\n=== Final State ===");
            for (Stock stock : stockRepository.findAll()) {
                System.out.println("\nStock: " + stock.getSymbol() + " @ $" + stock.getCurrentPrice());
                System.out.println("Pending buy orders: " + 
                    orderRepository.findByStockIdAndTypeAndStatus(stock.getId(), OrderType.BUY, OrderStatus.PENDING).size());
                System.out.println("Pending sell orders: " + 
                    orderRepository.findByStockIdAndTypeAndStatus(stock.getId(), OrderType.SELL, OrderStatus.PENDING).size());
                
                int completedBuys = orderRepository.findByStockIdAndTypeAndStatus(
                    stock.getId(), OrderType.BUY, OrderStatus.COMPLETED).size();
                int completedSells = orderRepository.findByStockIdAndTypeAndStatus(
                    stock.getId(), OrderType.SELL, OrderStatus.COMPLETED).size();
                System.out.println("Completed trades: " + completedBuys);
            }

            // Cleanup
            System.out.println("\nShutting down order expiry service...");
            expiryService.stop();
            System.out.println("Order expiry service stopped");

        } catch (Exception e) {
            System.err.println("Error in stock trading application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}