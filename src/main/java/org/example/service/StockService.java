package org.example.service;

import org.example.exception.InvalidQuantityException;
import org.example.exception.OutOfStockException;
import org.example.exception.ProductNotFoundException;
import org.example.repo.StockRepo;

public class StockService {

    private final StockRepo stockRepo;

    public StockService(StockRepo stockRepository) {
        this.stockRepo = stockRepository;
    }

    public synchronized Integer getStockBalance(String product) {
        Integer balance = stockRepo.findBalanceByProduct(product);

        if (balance == null)
            throw new ProductNotFoundException("there is no such product: " + product);

        return balance;
    }

    public void addProduct(String product, int quantity) {

        if (quantity <= 0)
            throw new InvalidQuantityException("quantity have to be positive number");

        synchronized (this) {
            Integer balance = stockRepo.findBalanceByProduct(product);

            if (balance == null)
                balance = 0;

            stockRepo.save(product, balance + quantity);
        }
    }

    public void reduceProduct(String product, int quantity) {

        if (quantity <= 0)
            throw new InvalidQuantityException("quantity have to be positive number");

        synchronized (this) {
            Integer balance = stockRepo.findBalanceByProduct(product);

            if (balance == null)
                throw new ProductNotFoundException("there is no such product: " + product);

            if (quantity > balance)
                throw new OutOfStockException("you can't reduce more items than available");

            stockRepo.save(product, balance - quantity);
        }
    }
}

