package org.example.service;

import org.example.dto.OrderDto;
import org.example.dto.OrderResponseDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Duration;

import reactor.test.StepVerifier;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class OrderEventsIntegrationTest {
    @LocalServerPort
    private int port;
    @Autowired
    private UserService userService;
    @Autowired
    private StockService stockService;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();

        userService.createUser("A");
        userService.createUser("B");
        stockService.addProduct("Mug", 2);
    }

    private Long createOrder(String username, String password) {
        OrderResponseDto order = webTestClient.post()
                .uri("/api/orders")
                .headers(h -> h.setBasicAuth(username, password))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"product\":\"Mug\",\"quantity\":1}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody(OrderResponseDto.class)
                .returnResult()
                .getResponseBody();
        Assertions.assertNotNull(order);
        return order.getOrderId();
    }


    // От имени A создать заказ и запросить его статус. Ожидаемый результат — CREATED
    @Test
    void createOrderAAndCheckStatus() {
        Long orderId = createOrder("A", "12345");

        webTestClient.get()
                .uri("/api/orders/{orderId}/status", orderId)
                .headers(h -> h.setBasicAuth("A", "12345"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(OrderDto.OrderStatus.class)
                .isEqualTo(OrderDto.OrderStatus.CREATED);
    }

    // Попробовать подписаться на заказ A без аутентификации и от имени B
    @Test
    void subscribeToOrderByUnauthorizedAndB() {
        Long orderId = createOrder("A", "12345");

        webTestClient.get()
                .uri("/api/orders/{orderId}/events", orderId)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isUnauthorized();

        webTestClient.get()
                .uri("/api/orders/{orderId}/events", orderId)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .headers(h -> h.setBasicAuth("B", "qwert"))
                .exchange()
                .expectStatus().isForbidden();
    }

    // От имени A открыть подписку. Получить первое событие CREATED
    // Оставить заказ неоплаченным на два интервала проверки
    // От имени A оплатить заказ
    @Test
    void trackOrderStatus() {
        Long orderId = createOrder("A", "12345");

        var status = webTestClient.get()
                .uri("/api/orders/{orderId}/events", orderId)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .headers(h -> h.setBasicAuth("A", "12345"))
                .exchange()
                .expectStatus().isOk()
                .returnResult(OrderDto.OrderStatus.class);

        StepVerifier.create(status.getResponseBody())
                .expectNext(OrderDto.OrderStatus.CREATED)
                .expectNoEvent(Duration.ofSeconds(3))
                .then(() -> webTestClient.post()
                        .uri("/api/orders/{orderId}/pay", orderId)
                        .headers(h -> h.setBasicAuth("A", "12345"))
                        .exchange()
                        .expectStatus().isOk())
                .expectNext(OrderDto.OrderStatus.PAID)
                .verifyComplete();
    }
}
