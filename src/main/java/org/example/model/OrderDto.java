package org.example.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
@RequiredArgsConstructor
public class OrderDto {
    @EqualsAndHashCode.Include
    private final Long id;
    private final UserDto user;
    private final OrderItem orderItem;
    @Setter
    private volatile OrderStatus status = OrderStatus.CREATED;

    @Getter
    @EqualsAndHashCode
    @ToString
    @RequiredArgsConstructor
    public static class OrderItem {
        private final String product;
        private final int quantity;
    }

    public enum OrderStatus {
        CREATED,
        PAID
    }
}




