package org.example.service;

import org.example.exception.InvalidQuantityException;
import org.example.exception.OutOfStockException;
import org.example.exception.ProductNotFoundException;
import org.example.repository.StockRepository;
import org.springframework.stereotype.Service;

@Service
public class StockService {

    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public Integer getStockBalance(String product) {
        Integer balance = stockRepository.findBalanceByProduct(product);

        if (balance == null)
            throw new ProductNotFoundException(product);

        return balance;
    }

    public void addProduct(String product, int quantity) {

        if (quantity <= 0)
            throw new InvalidQuantityException(quantity);

        stockRepository.changeBalance(product, (key, balance) -> {

            if (balance == null)
                balance = 0;

            return balance + quantity;
        });

    }

    public void reduceProduct(String product, int quantity) {

        if (quantity <= 0)
            throw new InvalidQuantityException(quantity);

        stockRepository.changeBalance(product, (key, balance) -> {
            if (balance == null)
                throw new ProductNotFoundException(product);

            if (quantity > balance)
                throw new OutOfStockException(product, quantity, balance);

            return balance - quantity;
        });
    }
}

