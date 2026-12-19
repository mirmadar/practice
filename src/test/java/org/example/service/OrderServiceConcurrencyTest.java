package org.example.service;

import org.example.exception.OutOfStockException;
import org.example.model.Order;
import org.example.model.User;
import org.example.repo.OrderRepo;
import org.example.repo.StockRepo;
import org.example.repo.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrderServiceConcurrencyTest {
    private UserService userService;
    private StockService stockService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        userService = new UserService(new UserRepo());
        stockService = new StockService(new StockRepo());
        orderService = new OrderService(new OrderRepo(), userService, stockService);
    }

    // В отдельном тесте оставить одну кружку. Сначала оформить покупки A и B по очереди,
    // затем на исходных данных запустить обе одновременно. В первом случае покупает A,
    // во втором — любой из двух. В обоих случаях создан один заказ, остаток 0
    @Test
    void oneItemTwoBuyersSequentially() {
        stockService.addProduct("mug", 1);
        User userA = userService.createUser("A");
        User userB = userService.createUser("B");

        orderService.createOrder(userA.getId(), "mug", 1);
        assertThrows(OutOfStockException.class, () -> orderService.createOrder(userB.getId(),
                "mug", 1));

        assertEquals(1, orderService.getAllUserOrders(userA.getId()).size());
        assertEquals(0, orderService.getAllUserOrders(userB.getId()).size());
        assertEquals(0, stockService.getStockBalance("mug"));
    }

    @Test
    void oneItemTwoBuyersConcurrently() throws ExecutionException, InterruptedException {
        stockService.addProduct("mug", 1);
        User userA = userService.createUser("A");
        User userB = userService.createUser("B");
        int successOrder = 0;

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CountDownLatch start = new CountDownLatch(1);

            Callable<Boolean> taskA = () -> {
                start.await();

                try {
                    orderService.createOrder(userA.getId(), "mug", 1);
                } catch (OutOfStockException e) {
                    return false;
                }
                return true;
            };

            Callable<Boolean> taskB = () -> {
                start.await();

                try {
                    orderService.createOrder(userB.getId(), "mug", 1);
                } catch (OutOfStockException e) {
                    return false;
                }
                return true;
            };

            Future<Boolean> futureA = executor.submit(taskA);
            Future<Boolean> futureB = executor.submit(taskB);

            start.countDown();

            boolean resultA = futureA.get();
            boolean resultB = futureB.get();

            if (resultA)
                successOrder++;
            if (resultB)
                successOrder++;
        }

        assertEquals(1, successOrder);
        assertEquals(1, orderService.getAllUserOrders(userA.getId()).size()
                + orderService.getAllUserOrders(userB.getId()).size());
        assertEquals(0, stockService.getStockBalance("mug"));
    }

    // Повторить проверку для 100 покупателей и 10 кружек. Каждый заказывает одну.
    // Обеспечить одновременный старт нескольких покупателей и дождаться результата каждой задачи
    @Test
    void hundredUsersAndTenMugsPlatformThreads() throws ExecutionException, InterruptedException {
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            hundredUsersAndTenMugsHelper(executor);
        }
    }

    @Test
    void hundredUsersAndTenMugsVirtualThreads() throws ExecutionException, InterruptedException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            hundredUsersAndTenMugsHelper(executor);
        }
    }

    private void hundredUsersAndTenMugsHelper(ExecutorService executor) throws ExecutionException, InterruptedException {
        stockService.addProduct("mug", 10);
        List<User> users = new ArrayList<>();
        int successOrder = 0;
        int failedOrder = 0;

        for (int i = 0; i < 100; i++) {
            users.add(userService.createUser("user" + i));
        }

        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futureList = new ArrayList<>();

        for (User user : users) {
            Callable<Boolean> task = () -> {
                start.await();
                try {
                    orderService.createOrder(user.getId(), "mug", 1);
                } catch (OutOfStockException e) {
                    return false;
                }
                return true;
            };

            futureList.add(executor.submit(task));
        }
        start.countDown();

        for (Future<Boolean> future : futureList) {
            if (future.get())
                successOrder++;
            else
                failedOrder++;
        }

        assertEquals(10, successOrder);
        assertEquals(90, failedOrder);
        assertEquals(0, stockService.getStockBalance("mug"));

        int orderCount = 0;
        Set<Long> orderIds = new HashSet<>();
        for (User user : users) {
            orderCount += orderService.getAllUserOrders(user.getId()).size();

            for (Order userOrder : orderService.getAllUserOrders(user.getId())) {
                orderIds.add(userOrder.getId());
            }
        }

        assertEquals(10, orderCount);
        assertEquals(10, orderIds.size());


    }
}
