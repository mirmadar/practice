package org.example.controller;

import org.example.dto.CreateOrderRequestDto;
import org.example.dto.OrderDto;
import org.example.dto.OrderResponseDto;
import org.example.dto.UserDetailsDto;
import org.example.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{orderId}")
    public OrderResponseDto getOrderById(@PathVariable Long orderId,
                                         @AuthenticationPrincipal UserDetailsDto principal) {
        Long userId = principal.getUserId();
        return OrderResponseDto.from(orderService.getOrderForUser(orderId, userId));
    }

    @GetMapping
    public List<OrderResponseDto> getAllUserOrders(@AuthenticationPrincipal UserDetailsDto principal) {
        return orderService.getAllUserOrders(principal.getUserId())
                .stream()
                .map(OrderResponseDto::from)
                .toList();
    }

    @GetMapping("/{orderId}/status")
    public Mono<OrderDto.OrderStatus> getOrderStatus(@PathVariable Long orderId,
                                                     @AuthenticationPrincipal UserDetailsDto principal) {
        Long userId = principal.getUserId();
        return Mono.fromSupplier(() ->
                orderService.getOrderStatus(orderId, userId)
        );
    }

    @GetMapping(value = "/{orderId}/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<OrderDto.OrderStatus> getOrderStatusEvents(@PathVariable Long orderId,
                                                           @AuthenticationPrincipal UserDetailsDto principal) {
        Long userId = principal.getUserId();
        orderService.getOrderForUser(orderId, userId);

        return Flux.interval(Duration.ZERO, Duration.ofSeconds(1))
                .map(tick -> orderService.getOrderStatus(orderId, userId))
                .distinctUntilChanged()
                .takeUntil(status -> status == OrderDto.OrderStatus.PAID);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDto createOrder(@Valid @RequestBody CreateOrderRequestDto request,
                                        @AuthenticationPrincipal UserDetailsDto principal) {
        Long userId = principal.getUserId();
        String product = request.getProduct();
        int quantity = request.getQuantity();
        return OrderResponseDto.from(orderService.createOrder(userId, product, quantity));
    }

    @PostMapping("/{orderId}/pay")
    public OrderResponseDto payOrder(@PathVariable Long orderId,
                                     @AuthenticationPrincipal UserDetailsDto principal) {
        Long userId = principal.getUserId();
        return OrderResponseDto.from(orderService.payOrder(orderId, userId));
    }
}
