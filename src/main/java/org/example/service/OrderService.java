package org.example.service;

import org.example.dto.OrderDto;
import org.example.dto.UserDto;
import org.example.exception.AccessDeniedException;
import org.example.exception.OrderAlreadyPaidException;
import org.example.exception.OrderNotFoundException;
import org.example.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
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

    public OrderDto getOrderById(Long orderId) {
        return orderRepository.findOrderById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    public List<OrderDto> getAllUserOrders(Long userId) {
        userService.getUserById(userId);
        return orderRepository.findOrdersByUserId(userId);
    }


    public OrderDto getOrderForUser(Long orderId, Long userId) {
        OrderDto order = getOrderById(orderId);
        if (!order.getUser().getId().equals(userId))
            throw new AccessDeniedException();
        else return order;
    }

    public OrderDto.OrderStatus getOrderStatus(Long orderId, Long userId) {
        return getOrderForUser(orderId, userId).getStatus();
    }

    public OrderDto createOrder(Long userId, String product, int quantity) {
        UserDto user = userService.getUserById(userId);

        stockService.reduceProduct(product, quantity);

        OrderDto.OrderItem orderItem = new OrderDto.OrderItem(product, quantity);

        OrderDto order = new OrderDto(orderIdCounter.incrementAndGet(), user, orderItem);
        orderRepository.save(order);

        return order;
    }

    public OrderDto payOrder(Long orderId, Long userId) {
        getOrderForUser(orderId, userId);
        return orderRepository.changeStatus(orderId, (key, order) -> {
            if (order == null)
                throw new OrderNotFoundException(orderId);

            if (order.getStatus() == OrderDto.OrderStatus.PAID)
                throw new OrderAlreadyPaidException(orderId);

            order.setStatus(OrderDto.OrderStatus.PAID);
            return order;
        });
    }
}
