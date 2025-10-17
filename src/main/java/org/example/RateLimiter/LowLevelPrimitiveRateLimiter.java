package org.example.RateLimiter;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class LowLevelPrimitiveRateLimiter {
    int rate; // in transactions per second
    int bucketCapacity;
    Thread bucketFiller;
    boolean isShutdown = false;

    LowLevelPrimitiveRateLimiter(int rate) {
        this.rate = rate;
        bucketFiller = new Thread(this::fillBucket);
        bucketFiller.start();
    }

    void shutdown() {
        synchronized (this) {
            isShutdown = true;
        }
        try {
            bucketFiller.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    void fillBucket() {
        while(!isShutdown) {
            synchronized (this) {
                bucketCapacity = rate;
                notifyAll();
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    void run(RequestParameters requestParameters) {
        synchronized (this) {
            while (bucketCapacity==0) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            bucketCapacity--;
        }
        System.out.println("Task queued");
    }

    public static void main(String[] args) {
        LowLevelPrimitiveRateLimiter obj = new LowLevelPrimitiveRateLimiter(2);
        ExecutorService executorService = Executors.newFixedThreadPool(10);
        long start = (System.currentTimeMillis());
        for(int i=0;i<20;i++) {
            final int index = i;
            executorService.submit(() -> { obj.run(new RequestParameters(index, "Robin", true)); });
        }

        executorService.shutdown();
        try {
            executorService.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        obj.shutdown();
        long end = System.currentTimeMillis();
        System.out.println("Time take to get done with 20 requests when rate is 3 is: " + (end - start) + " miliseconds");
    }
}
