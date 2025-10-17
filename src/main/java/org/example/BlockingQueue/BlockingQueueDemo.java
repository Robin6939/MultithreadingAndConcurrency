package org.example.BlockingQueue;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BlockingQueueDemo {

    public static void main(String[] args) {
        BlockingQueue1<Integer> queue = new BlockingQueue1<>(5); // capacity = 5
//        BlockingQueue2<Integer> queue = new BlockingQueue2<>(5); // capacity = 5
        ExecutorService executor = Executors.newFixedThreadPool(6);

        // Two producers
        for (int i = 1; i <= 2; i++) {
            int producerId = i;
            executor.submit(() -> {
                Random rand = new Random();
                for (int j = 0; j < 10; j++) {
                    try {
                        int item = producerId * 100 + j;
                        queue.enqueue(item);
                        System.out.println("Producer " + producerId + " enqueued " + item);
                        Thread.sleep(rand.nextInt(500)); // simulate work
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
        }

        // Four consumers
        for (int i = 1; i <= 4; i++) {
            int consumerId = i;
            executor.submit(() -> {
                Random rand = new Random();
                for (int j = 0; j < 5; j++) { // each consumes 5 items
                    try {
                        Integer item = queue.dequeue();
                        System.out.println("Consumer " + consumerId + " dequeued " + item);
                        Thread.sleep(rand.nextInt(800)); // simulate work
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
        }

        executor.shutdown();
    }
}
