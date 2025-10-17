package org.example.RateLimiter;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class DriverBlockingQueueBlocking {
    private final ConcurrentLinkedQueue<Long> queue; // stores timestamps
    private final AtomicInteger count; // tracks number of active requests in window
    private final Server server;
    private final ExecutorService executorService;
    private final int rateLimit; // requests per second

    DriverBlockingQueueBlocking(int rateLimit) {
        this.rateLimit = rateLimit;
        this.queue = new ConcurrentLinkedQueue<>();
        this.count = new AtomicInteger(0);
        this.server = new Server(500);
        this.executorService = Executors.newCachedThreadPool();
    }

    // Remove expired timestamps
    private void clearOldTimestamps() {
        long now = System.currentTimeMillis();
        while (!queue.isEmpty() && queue.peek() < now - 1000) {
            queue.poll();             // remove expired
            count.decrementAndGet();  // update counter
        }
    }

    public void run(RequestParameters requestParameters) {
        executorService.submit(() -> {
            try {
                while (true) {
                    clearOldTimestamps();

                    int current = count.incrementAndGet();
                    if (current <= rateLimit) {
                        queue.add(System.currentTimeMillis());
                        server.run(requestParameters);
                        break; // done, exit loop
                    } else {
                        // rollback increment & wait a bit before retry
                        count.decrementAndGet();
                        Thread.sleep(10); // small backoff
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Thread interrupted while waiting for rate limit slot.");
            }
        });
    }
}
