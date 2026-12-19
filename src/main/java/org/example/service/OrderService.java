package org.example.service;

import org.example.exception.OrderAlreadyPaidException;
import org.example.exception.OrderNotFoundException;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.User;
import org.example.repo.OrderRepo;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class OrderService {
    private final OrderRepo orderRepo;
    private final UserService userService;
    private final StockService stockService;
    private final AtomicLong orderIdCounter = new AtomicLong(0);

    public OrderService(OrderRepo orderRepo, UserService userService, StockService stockService) {
        this.orderRepo = orderRepo;
        this.userService = userService;
        this.stockService = stockService;
    }

    public Order getOrder(Long orderId) {
        return orderRepo.findOrderById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("order not found"));
    }

    public List<Order> getAllUserOrders(Long userId) {
        userService.getUser(userId);
        return orderRepo.findOrdersByUserId(userId);
    }

    public Order createOrder(Long userId, String product, int quantity) {
        User user = userService.getUser(userId);

        stockService.reduceProduct(product, quantity);

        OrderItem orderItem = new OrderItem(product, quantity);

        Order order = new Order(orderIdCounter.incrementAndGet(), user, orderItem);
        orderRepo.save(order);

        return order;
    }

    public Order payOrder(Long orderId) {
        Order order = getOrder(orderId);

        synchronized (order) {
            if (order.getStatus() == OrderStatus.PAID)
                throw new OrderAlreadyPaidException("this order already paid");

            order.pay();
        }
        return order;
    }
}
