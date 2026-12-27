package org.example.service;

import org.example.dto.OrderDto;
import org.example.dto.UserDto;
import org.example.exception.OutOfStockException;
import org.example.repository.OrderRepository;
import org.example.repository.StockRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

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

@SpringBootTest
@ActiveProfiles("test")
public class OrderServiceSpringConcurrencyTest {
    @Autowired
    private UserService userService;
    @Autowired
    private StockService stockService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private OrderRepository orderRepository;

    @AfterEach
    void cleanUp() {
        userRepository.clear();
        stockRepository.clear();
        orderRepository.clear();
    }

    // В отдельном тесте оставить одну кружку. Сначала оформить покупки A и B по очереди,
    // затем на исходных данных запустить обе одновременно. В первом случае покупает A,
    // во втором — любой из двух. В обоих случаях создан один заказ, остаток 0
    @Test
    void springOneItemTwoBuyersSequentially() {
        stockService.addProduct("mug", 1);
        UserDto userA = userService.createUser("A", "123");
        UserDto userB = userService.createUser("B", "123");

        orderService.createOrder(userA.getId(), "mug", 1);
        assertThrows(OutOfStockException.class, () -> orderService.createOrder(userB.getId(),
                "mug", 1));

        assertEquals(1, orderService.getAllUserOrders(userA.getId()).size());
        assertEquals(0, orderService.getAllUserOrders(userB.getId()).size());
        assertEquals(0, stockService.getStockBalance("mug"));
    }

    @Test
    void springOneItemTwoBuyersConcurrently() throws ExecutionException, InterruptedException {
        stockService.addProduct("mug", 1);
        UserDto userA = userService.createUser("A", "123");
        UserDto userB = userService.createUser("B", "123");
        int successOrder = 0;

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CountDownLatch start = new CountDownLatch(2);

            Callable<Boolean> taskA = () -> {
                start.countDown();
                start.await();

                try {
                    orderService.createOrder(userA.getId(), "mug", 1);
                } catch (OutOfStockException e) {
                    return false;
                }
                return true;
            };

            Callable<Boolean> taskB = () -> {
                start.countDown();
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
    void springHundredUsersAndTenMugsPlatformThreads() throws ExecutionException, InterruptedException {
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            springHundredUsersAndTenMugsHelper(executor, 10);
        }
    }

    @Test
    void springHundredUsersAndTenMugsVirtualThreads() throws ExecutionException, InterruptedException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            springHundredUsersAndTenMugsHelper(executor, 100);
        }
    }

    private void springHundredUsersAndTenMugsHelper(ExecutorService executor, int numberOfTasks) throws ExecutionException, InterruptedException {
        stockService.addProduct("mug", 10);
        List<UserDto> users = new ArrayList<>();
        int successOrder = 0;
        int failedOrder = 0;

        for (int i = 0; i < 100; i++) {
            users.add(userService.createUser("user" + i, "123"));
        }

        CountDownLatch start = new CountDownLatch(numberOfTasks);
        List<Future<Boolean>> futureList = new ArrayList<>();

        for (UserDto user : users) {
            Callable<Boolean> task = () -> {
                start.countDown();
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
        for (UserDto user : users) {
            orderCount += orderService.getAllUserOrders(user.getId()).size();

            for (OrderDto userOrder : orderService.getAllUserOrders(user.getId())) {
                orderIds.add(userOrder.getId());
            }
        }

        assertEquals(10, orderCount);
        assertEquals(10, orderIds.size());


    }
}
