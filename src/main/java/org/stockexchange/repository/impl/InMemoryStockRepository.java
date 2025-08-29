package org.stockexchange.repository.impl;

import org.stockexchange.model.Stock;
import org.stockexchange.repository.StockRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryStockRepository implements StockRepository {
    private final Map<UUID, Stock> storage = new ConcurrentHashMap<>();
    private final Map<String, Stock> symbolToStock = new ConcurrentHashMap<>();

    @Override
    public Stock save(Stock stock) {
        storage.put(stock.getId(), stock);
        symbolToStock.put(stock.getSymbol(), stock);
        return stock;
    }

    @Override
    public Optional<Stock> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Stock> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(UUID id) {
        Stock stock = storage.remove(id);
        if (stock != null) {
            symbolToStock.remove(stock.getSymbol());
        }
    }

    @Override
    public boolean exists(UUID id) {
        return storage.containsKey(id);
    }

    @Override
    public Optional<Stock> findBySymbol(String symbol) {
        return Optional.ofNullable(symbolToStock.get(symbol));
    }
} 