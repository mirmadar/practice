package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDto {
    private Long orderId;
    private String product;
    private int quantity;
    private OrderDto.OrderStatus status;

    public static OrderResponseDto from(OrderDto order) {
        return new OrderResponseDto(
                order.getId(),
                order.getOrderItem().getProduct(),
                order.getOrderItem().getQuantity(),
                order.getStatus()
        );
    }
}
