package org.example.repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public class StockRepository {
    private final Map<String, Integer> stockBalance = new ConcurrentHashMap<>();

    public Integer findBalanceByProduct(String product) {
        return stockBalance.get(product);
    }

    public void changeBalance(String product, BiFunction<String, Integer, Integer> rule) {
        stockBalance.compute(product, rule);
    }
}
