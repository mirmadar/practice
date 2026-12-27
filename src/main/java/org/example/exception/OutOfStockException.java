package org.example.exception;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String product, int requested, int available) {
        super("Not enough " + product + " in stock: requested " + requested + ", available " + available);
    }
}
