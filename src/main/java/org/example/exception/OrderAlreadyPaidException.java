package org.example.exception;

public class OrderAlreadyPaidException extends RuntimeException {
    public OrderAlreadyPaidException(String msg) {
        super(msg);
    }
}
