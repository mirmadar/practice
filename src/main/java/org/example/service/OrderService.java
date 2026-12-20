package org.example.service;

import org.example.exception.OrderAlreadyPaidException;
import org.example.exception.OrderNotFoundException;
import org.example.model.OrderDto;
import org.example.model.UserDto;
import org.example.repository.OrderRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class OrderService {
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final StockService stockService;
    private final AtomicLong orderIdCounter = new AtomicLong(0);

    public OrderService(OrderRepository orderRepository, UserService userService, StockService stockService) {
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.stockService = stockService;
    }

    public OrderDto getOrder(Long orderId) {
        return orderRepository.findOrderById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("order not found"));
    }

    public List<OrderDto> getAllUserOrders(Long userId) {
        userService.getUser(userId);
        return orderRepository.findOrdersByUserId(userId);
    }

    public OrderDto createOrder(Long userId, String product, int quantity) {
        UserDto user = userService.getUser(userId);

        stockService.reduceProduct(product, quantity);

        OrderDto.OrderItem orderItem = new OrderDto.OrderItem(product, quantity);

        OrderDto order = new OrderDto(orderIdCounter.incrementAndGet(), user, orderItem);
        orderRepository.save(order);

        return order;
    }

    public void payOrder(Long orderId) {
        orderRepository.changeStatus(orderId, (key, order) -> {
            if (order == null)
                throw new OrderNotFoundException("order not found");

            if (order.getStatus() == OrderDto.OrderStatus.PAID)
                throw new OrderAlreadyPaidException("this order already paid");

            order.setStatus(OrderDto.OrderStatus.PAID);
            return order;
        });
    }
}
