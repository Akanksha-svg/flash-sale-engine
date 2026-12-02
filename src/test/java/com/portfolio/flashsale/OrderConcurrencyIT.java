package com.portfolio.flashsale;

import com.portfolio.flashsale.domain.ProductDrop;
import com.portfolio.flashsale.exception.OutOfStockException;
import com.portfolio.flashsale.repository.OrderRepository;
import com.portfolio.flashsale.repository.ProductDropRepository;
import com.portfolio.flashsale.service.OrderService;
import com.portfolio.flashsale.web.CreateOrderRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class OrderConcurrencyIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductDropRepository dropRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldNeverOversellWhenFiftyUsersBuyTenItemsConcurrently() throws InterruptedException {
        UUID dropId = UUID.randomUUID();
        dropRepository.saveAndFlush(new ProductDrop(dropId, "TEST-DROP-50", "Limited Watch", 25000, 10));

        int threadCount = 50;
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        AtomicInteger successes = new AtomicInteger();
        AtomicInteger outOfStockFailures = new AtomicInteger();

        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < threadCount; i++) {
                final int userIndex = i;
                executor.submit(() -> {
                    readyLatch.countDown();
                    try {
                        startLatch.await();
                        orderService.placeOrder(
                                "idem-key-" + userIndex,
                                new CreateOrderRequest(dropId, "user" + userIndex + "@example.com", 1)
                        );
                        successes.incrementAndGet();
                    } catch (OutOfStockException e) {
                        outOfStockFailures.incrementAndGet();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        doneLatch.countDown();
                    }
                });
            }

            readyLatch.await();
            startLatch.countDown(); // Release all 50 virtual threads simultaneously
            doneLatch.await();
        }

        ProductDrop updatedDrop = dropRepository.findById(dropId).orElseThrow();
        assertThat(successes.get()).isEqualTo(10);
        assertThat(outOfStockFailures.get()).isEqualTo(40);
        assertThat(updatedDrop.getAvailableStock()).isZero();
        assertThat(orderRepository.count()).isEqualTo(10);
    }
}
