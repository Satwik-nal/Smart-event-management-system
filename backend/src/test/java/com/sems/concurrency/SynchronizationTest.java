package com.sems.concurrency;

import com.sems.entity.TicketTier;
import com.sems.exception.SeatUnavailableException;
import com.sems.service.ConcurrencyLockManager;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class SynchronizationTest {

    @Test
    void synchronizedTicketTierPreventsOversellingAcrossConcurrentThreads() throws InterruptedException {
        TicketTier tier = new TicketTier("VIP", new BigDecimal("1000.00"), 5);
        int threadCount = 20;
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger soldOutCount = new AtomicInteger(0);

        try (ExecutorService pool = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < threadCount; i++) {
                pool.submit(() -> {
                    ready.countDown();
                    try {
                        start.await();
                        tier.register(1);
                        successCount.incrementAndGet();
                    } catch (SeatUnavailableException e) {
                        soldOutCount.incrementAndGet();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        done.countDown();
                    }
                });
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            assertTrue(done.await(5, TimeUnit.SECONDS));
        }

        assertEquals(5, successCount.get(), "Exactly 5 threads should acquire seats");
        assertEquals(15, soldOutCount.get(), "Remaining 15 threads must fail cleanly");
        assertEquals(0, tier.getAvailableSeats(), "Available seats must never go below zero");
    }

    @Test
    void lockManagerSerializesConcurrentUpdatesPerTier() throws InterruptedException {
        ConcurrencyLockManager lockManager = new ConcurrencyLockManager();
        int threadCount = 25;
        int[] nonAtomicCounter = {0};
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);

        try (ExecutorService pool = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < threadCount; i++) {
                pool.submit(() -> {
                    try {
                        start.await();
                        lockManager.runWithTierLock(1L, () -> {
                            int current = nonAtomicCounter[0];
                            Thread.yield();
                            nonAtomicCounter[0] = current + 1;
                            return nonAtomicCounter[0];
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        done.countDown();
                    }
                });
            }

            start.countDown();
            assertTrue(done.await(5, TimeUnit.SECONDS));
        }

        assertEquals(threadCount, nonAtomicCounter[0], "Per-tier synchronized monitor must prevent lost updates");
    }
}
