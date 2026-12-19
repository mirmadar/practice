package org.example.model;

import java.util.Objects;

public class Order {
    private final Long id;
    private final User user;
    private final OrderItem orderItem;
    private OrderStatus status;

    public Order(Long id, User user, OrderItem orderItem) {
        this.id = id;
        this.user = user;
        this.orderItem = orderItem;
        this.status = OrderStatus.CREATED;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public OrderItem getOrderItem() {
        return orderItem;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void pay() {
        status = OrderStatus.PAID;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Order №" + id + "\nUser: " + user +
                "\nItems: " + orderItem +
                "\nStatus: " + status;
    }
}
