package org.example.service;

import org.example.dto.OrderDto;
import org.example.dto.UserDto;
import org.example.exception.InvalidQuantityException;
import org.example.exception.OrderAlreadyPaidException;
import org.example.exception.OrderNotFoundException;
import org.example.exception.OutOfStockException;
import org.example.exception.ProductNotFoundException;
import org.example.exception.UserNotFoundException;
import org.example.repository.OrderRepository;
import org.example.repository.StockRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


class OrderServiceTest {
    private UserService userService;
    private StockService stockService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        userService = new UserService(new UserRepository());
        stockService = new StockService(new StockRepository());
        orderService = new OrderService(new OrderRepository(), userService, stockService);
    }

    // На складе пять кружек. Покупатель A дважды заказывает по две кружки.
    // Присвоить заказам разные номера. Для каждого сохранить владельца, товар,
    // количество и статус. Остаток — одна кружка.
    @Test
    void duplicateOrderBySingleUser() {
        stockService.addProduct("mug", 5);
        UserDto userA = userService.createUser("A", "123");

        OrderDto firstOrder = orderService.createOrder(userA.getId(), "mug", 2);
        OrderDto secondOrder = orderService.createOrder(userA.getId(), "mug", 2);

        assertEquals(1, stockService.getStockBalance("mug"));

        assertNotEquals(firstOrder.getId(), secondOrder.getId());

        assertEquals(userA, firstOrder.getUser());
        assertEquals("mug", firstOrder.getOrderItem().getProduct());
        assertEquals(2, firstOrder.getOrderItem().getQuantity());
        assertEquals(OrderDto.OrderStatus.CREATED, firstOrder.getStatus());

        assertEquals(userA, secondOrder.getUser());
        assertEquals("mug", secondOrder.getOrderItem().getProduct());
        assertEquals(2, secondOrder.getOrderItem().getQuantity());
        assertEquals(OrderDto.OrderStatus.CREATED, secondOrder.getStatus());
    }

    // Найти первый заказ по номеру, оплатить его дважды и заново прочитать оба заказа.
    // Оплачен только первый. Остаток не изменился.
    @Test
    void doublePaymentForSingleOrder() {
        stockService.addProduct("mug", 5);
        UserDto userA = userService.createUser("A", "123");

        OrderDto firstOrder = orderService.createOrder(userA.getId(), "mug", 2);
        OrderDto secondOrder = orderService.createOrder(userA.getId(), "mug", 2);

        orderService.payOrder(firstOrder.getId(), userA.getId());
        assertThrows(OrderAlreadyPaidException.class, () -> orderService.payOrder(firstOrder.getId(), userA.getId()));

        OrderDto paidOrder = orderService.getOrderById(firstOrder.getId());
        OrderDto notPaidOrder = orderService.getOrderById(secondOrder.getId());

        assertEquals(OrderDto.OrderStatus.PAID, paidOrder.getStatus());
        assertEquals(OrderDto.OrderStatus.CREATED, notPaidOrder.getStatus());

        assertEquals(1, stockService.getStockBalance("mug"));
    }

    // Проверить в JUnit, что у A в списке два заказа, а у B — пустой список.
    // Запрос несуществующего номера возвращает ошибку, а не пустой заказ.
    @Test
    void userAHasTwoOrdersAndUserBHasNone() {
        stockService.addProduct("mug", 5);
        UserDto userA = userService.createUser("A", "123");
        UserDto userB = userService.createUser("B", "123");

        orderService.createOrder(userA.getId(), "mug", 2);
        orderService.createOrder(userA.getId(), "mug", 2);

        List<OrderDto> userAOrders = orderService.getAllUserOrders(userA.getId());
        List<OrderDto> userBOrders = orderService.getAllUserOrders(userB.getId());

        assertEquals(2, userAOrders.size());
        assertTrue(userBOrders.isEmpty());

        assertThrows(OrderNotFoundException.class, () -> orderService.getOrderById(345L));
    }

    // В тесте собрать номера покупок A и проверить, что среди них нет повторов.
    @Test
    void orderIdsAreUnique() {
        stockService.addProduct("mug", 5);
        UserDto userA = userService.createUser("A", "123");

        orderService.createOrder(userA.getId(), "mug", 2);
        orderService.createOrder(userA.getId(), "mug", 2);

        List<OrderDto> userAOrders = orderService.getAllUserOrders(userA.getId());
        Set<Long> orderIds = new HashSet<>();

        for (OrderDto order : userAOrders) {
            orderIds.add(order.getId());
        }

        assertEquals(2, userAOrders.size());
        assertEquals(userAOrders.size(), orderIds.size());
    }

    // При остатке 1 проверить заказы на 0 и 2 кружки. В первом случае
    // причина отказа — неверное количество, во втором — нехватка товара.
    @Test
    void invalidQuantityForOrder() {
        stockService.addProduct("mug", 1);
        UserDto userA = userService.createUser("A", "123");

        assertThrows(InvalidQuantityException.class, () -> orderService.createOrder(userA.getId(),
                "mug", 0));

        assertEquals(1, stockService.getStockBalance("mug"));
        assertEquals(0, orderService.getAllUserOrders(userA.getId()).size());
    }

    @Test
    void unavailableQuantityForOrder() {
        stockService.addProduct("mug", 1);
        UserDto userA = userService.createUser("A", "123");

        assertThrows(OutOfStockException.class, () -> orderService.createOrder(userA.getId(),
                "mug", 2));

        assertEquals(1, stockService.getStockBalance("mug"));
        assertEquals(0, orderService.getAllUserOrders(userA.getId()).size());
    }

    // Для неизвестного товара и отсутствующего покупателя вернуть отдельные ошибки.
    // После каждого отказа проверить в JUnit, что остаток и число заказов не изменились.
    @Test
    void unknownProduct() {
        stockService.addProduct("mug", 1);
        UserDto userA = userService.createUser("A", "123");

        assertThrows(ProductNotFoundException.class, () -> orderService.createOrder(userA.getId(),
                "cup", 1));

        assertEquals(1, stockService.getStockBalance("mug"));
        assertEquals(0, orderService.getAllUserOrders(userA.getId()).size());
    }

    @Test
    void unknownUser() {
        stockService.addProduct("mug", 1);
        UserDto userA = userService.createUser("A", "123");

        assertThrows(UserNotFoundException.class, () -> orderService.createOrder(100L,
                "mug", 1));

        assertEquals(1, stockService.getStockBalance("mug"));
        assertEquals(0, orderService.getAllUserOrders(userA.getId()).size());
    }

}