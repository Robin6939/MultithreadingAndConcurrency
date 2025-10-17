package org.example.RateLimiter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TokenBucketRateLimiter {
    private final int capacity;      // max tokens bucket can hold
    private final int refillRate;    // tokens per second
    private double tokens;           // current available tokens
    private long lastRefillTimestamp;

    private final Server server;
    private final ExecutorService executorService;

    public TokenBucketRateLimiter(int capacity, int refillRate) {
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.tokens = capacity; // start full
        this.lastRefillTimestamp = System.currentTimeMillis();
        this.server = new Server(500);
        this.executorService = Executors.newCachedThreadPool();
    }

    private synchronized boolean tryConsume() {
        refill();

        if (tokens >= 1) {
            tokens -= 1;
            return true;
        }
        return false;
    }

    private void refill() {
        long now = System.currentTimeMillis();
        double tokensToAdd = ((now - lastRefillTimestamp) / 1000.0) * refillRate;
        if (tokensToAdd > 0) {
            tokens = Math.min(capacity, tokens + tokensToAdd);
            lastRefillTimestamp = now;
        }
    }

    public void run(RequestParameters requestParameters) {
        executorService.submit(() -> {
            try {
                // block until we get a token
                while (true) {
                    if (tryConsume()) {
                        server.run(requestParameters);
                        break;
                    }
                    Thread.sleep(10); // wait and retry
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
