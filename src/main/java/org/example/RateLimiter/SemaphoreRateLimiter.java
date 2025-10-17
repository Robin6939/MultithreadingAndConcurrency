package org.example.RateLimiter;

import java.util.concurrent.*;

public class SemaphoreRateLimiter {
    private final Semaphore semaphore;
    private final ScheduledExecutorService refillScheduler;
    private final int rateLimit; // tokens per second
    private final Server server;
    private final ExecutorService executorService;

    public SemaphoreRateLimiter(int rateLimit) {
        this.rateLimit = rateLimit;
        this.semaphore = new Semaphore(0); // start empty
        this.refillScheduler = Executors.newScheduledThreadPool(1);
        this.server = new Server(500);
        this.executorService = Executors.newCachedThreadPool();

        // Refill permits every second
        refillScheduler.scheduleAtFixedRate(() -> {
            semaphore.release(rateLimit); 
            // ensures "rateLimit" requests per second
            // if more permits exist, that's fine (burst possible if not capped)
        }, 0, 1, TimeUnit.SECONDS);
    }

    public void run(RequestParameters requestParameters) {
        executorService.submit(() -> {
            try {
                semaphore.acquire(); // blocks until token available
                server.run(requestParameters);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
