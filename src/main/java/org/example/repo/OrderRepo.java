package org.example.repo;

import org.example.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class OrderRepo {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();

    public Optional<Order> findOrderById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> findOrdersByUserId(Long id) {
        List<Order> userOrders = new ArrayList<>();

        for (Order order : orders.values()) {
            if (order.getUser().getId().equals(id))
                userOrders.add(order);
        }

        return userOrders;
    }

    public void save(Order order) {
        orders.put(order.getId(), order);
    }
}
