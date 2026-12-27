package org.example.exception;

public class OrderAlreadyPaidException extends RuntimeException {
    public OrderAlreadyPaidException(Long orderId) {
        super("Order with id=" + orderId + " already paid");
    }
}
