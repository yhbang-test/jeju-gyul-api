package com.jejugyul.jeju_gyul_api.product;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class StockServiceConcurrencyTest {

    private static final Long OPTION_ID = 1L;   // 한라봉 3kg

    @Autowired StockService stockService;
    @Autowired JdbcTemplate jdbcTemplate;

    private Integer originalStock;

    @BeforeEach
    void 테스트_전에_원래_재고_기억하기() {
        originalStock = getStock();
    }

    @AfterEach
    void 테스트_후에_원래_재고로_되돌리기() {
        setStock(originalStock);
    }

    @Test
    void 재고_100개를_100명이_동시에_1개씩_사면_재고는_0() throws InterruptedException {
        setStock(100);

        runConcurrently(100, () -> stockService.decrease(OPTION_ID, 1));

        assertThat(getStock()).isEqualTo(0);
    }

    @Test
    void 재고_5개를_10명이_동시에_사면_5명만_성공() throws InterruptedException {
        setStock(5);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger fail = new AtomicInteger();

        runConcurrently(10, () -> {
            try {
                stockService.decrease(OPTION_ID, 1);
                success.incrementAndGet();
            } catch (IllegalArgumentException e) {   // 재고 부족
                fail.incrementAndGet();
            }
        });

        assertThat(success.get()).isEqualTo(5);
        assertThat(fail.get()).isEqualTo(5);
        assertThat(getStock()).isEqualTo(0);   // 마이너스로 안 내려감
    }

    // ===== 도우미 메서드 =====

    // 작업을 count번 "동시에" 실행하고, 전부 끝날 때까지 기다림
    private void runConcurrently(int count, Runnable task) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(32);   // 동시에 일하는 직원 32명
        CountDownLatch latch = new CountDownLatch(count);              // 끝난 사람 세는 카운터

        for (int i = 0; i < count; i++) {
            executor.submit(() -> {
                try {
                    task.run();
                } finally {
                    latch.countDown();   // 하나 끝날 때마다 -1
                }
            });
        }
        latch.await();       // 카운터가 0이 될 때까지 기다림
        executor.shutdown();
    }

    private Integer getStock() {
        return jdbcTemplate.queryForObject(
                "SELECT stock FROM product_option WHERE id = ?", Integer.class, OPTION_ID);
    }

    private void setStock(int stock) {
        jdbcTemplate.update("UPDATE product_option SET stock = ? WHERE id = ?", stock, OPTION_ID);
    }
}