package org.example.repository;

import org.example.dto.OrderDto;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

@Repository
public class OrderRepository {
    private final Map<Long, OrderDto> orders = new ConcurrentHashMap<>();

    public Optional<OrderDto> findOrderById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<OrderDto> findOrdersByUserId(Long id) {
        List<OrderDto> userOrders = new ArrayList<>();

        for (OrderDto order : orders.values()) {
            if (order.getUser().getId().equals(id))
                userOrders.add(order);
        }

        return userOrders;
    }

    public void save(OrderDto order) {
        orders.put(order.getId(), order);
    }

    public OrderDto changeStatus(Long orderId, BiFunction<Long, OrderDto, OrderDto> rule) {
        return orders.compute(orderId, rule);
    }

    public void clear() {
        orders.clear();
    }
}
