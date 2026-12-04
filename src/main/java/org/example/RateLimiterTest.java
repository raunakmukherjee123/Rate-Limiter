package org.example;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiterTest {

    public static void main(String[] args) throws InterruptedException {

        testSequentialRequests();

        testConcurrentRequests();

    }

    // Test 1: Sequential requests
    static void testSequentialRequests() throws InterruptedException {

        System.out.println("Sequential Test");

        RateLimiter limiter = new RateLimiter(2);

        System.out.println(limiter.allowRequest()); // true
        System.out.println(limiter.allowRequest()); // true
        System.out.println(limiter.allowRequest()); // false

        // Wait for the next fixed window
        Thread.sleep(1100);

        System.out.println(limiter.allowRequest()); // true
    }


    // Test 2: Concurrent requests
    static void testConcurrentRequests() throws InterruptedException {

        System.out.println("\nConcurrent Test");

        int limit = 10;
        int totalThreads = 50;
        int requestsPerThread = 20;

        RateLimiter limiter = new RateLimiter(limit);

        ExecutorService executor =
                Executors.newFixedThreadPool(totalThreads);

        CountDownLatch ready =
                new CountDownLatch(totalThreads);

        CountDownLatch start =
                new CountDownLatch(1);

        AtomicInteger allowed = new AtomicInteger(0);
        AtomicInteger rejected = new AtomicInteger(0);

        // Count successful requests in each fixed window
        Map<Long, AtomicInteger> windowCounts =
                new ConcurrentHashMap<>();

        for (int i = 0; i < totalThreads; i++) {

            executor.submit(() -> {

                ready.countDown();

                try {
                    start.await();

                    for (int j = 0; j < requestsPerThread; j++) {

                        long before = System.nanoTime() / 1_000_000_000L;

                        boolean result = limiter.allowRequest();

                        long after = System.nanoTime() / 1_000_000_000L;

                        if (result) {
                            allowed.incrementAndGet();

                            // Count only calls entirely within
                            // one observed time window
                            if (before == after) {

                                windowCounts.computeIfAbsent(before,
                                                k -> new AtomicInteger(0))
                                        .incrementAndGet();
                            }

                        } else {
                            rejected.incrementAndGet();
                        }
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

            });
        }

        // Wait until all worker threads are ready
        ready.await();

        // Release all workers together
        start.countDown();

        executor.shutdown();

        executor.awaitTermination(30, TimeUnit.SECONDS);

        System.out.println("Allowed: " + allowed.get());
        System.out.println("Rejected: " + rejected.get());

        // Verify that no observed window exceeded the limit
        for (Map.Entry<Long, AtomicInteger> entry :
                windowCounts.entrySet()) {

            int count = entry.getValue().get();

            System.out.println(
                    "Window: " + entry.getKey() +
                            " | Allowed: " + count
            );

            if (count > limit) {
                throw new AssertionError(
                        "Rate limit exceeded!"
                );
            }
        }

        System.out.println("Concurrency test completed.");
    }
}


