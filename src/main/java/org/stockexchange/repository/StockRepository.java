package org.stockexchange.repository;

import org.stockexchange.model.Stock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockRepository {
    Stock save(Stock stock);
    Optional<Stock> findById(UUID id);
    List<Stock> findAll();
    void deleteById(UUID id);
    boolean exists(UUID id);
    Optional<Stock> findBySymbol(String symbol);
} 