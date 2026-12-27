package org.example.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String product) {
        super("Product " + product + " not found");
    }
}
