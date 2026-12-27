package org.example.exception;

public class InvalidQuantityException extends RuntimeException {
    public InvalidQuantityException(int quantity) {
        super("Quantity has to be positive, got " + quantity);
    }
}
