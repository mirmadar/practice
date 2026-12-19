package org.example.repo;

import java.util.HashMap;
import java.util.Map;

public class StockRepo {
    private final Map<String, Integer> stockBalance = new HashMap<>();

    public Integer findBalanceByProduct(String product) {
        return stockBalance.get(product);
    }

    public void save(String product, int quantity) {
        stockBalance.put(product, quantity);
    }
}
