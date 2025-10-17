package org.example.SystemCoding2;

import java.util.ArrayDeque;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/*
You are asked to implement a bounded blocking queue in Java only using synchronized, wait, and notify (no other concurrency utilities)

Requirements:
The queue has a fixed capacity N.
Multiple producer threads may call enqueue(x) to insert items.
If the queue is full, the producer must block until space becomes available.
Multiple consumer threads may call dequeue() to remove items.
If the queue is empty, the consumer must block until an item is available.

Fairness requirement:
Producers and consumers should be woken up in FIFO order of waiting.
(i.e., no thread should be starved — implement a fair scheduling discipline).
You must write a demo main() method where:
3 producer threads and 3 consumer threads run concurrently.
Producers enqueue integers (e.g., sequential numbers).
Consumers dequeue and print them.
 */
public class FairBoundedBlockingQueue<T> {
    private final int capacity;
    private final Queue<T> queue;

    Queue<Thread> waitingEnqueue = new LinkedList<>();
    Queue<Thread> waitingDequeue = new LinkedList<>();

    FairBoundedBlockingQueue(int capacity) {
        this.capacity = capacity;
        this.queue = new ArrayDeque<>();
    }

    void enqueue(T element) {
        synchronized (this) {
            waitingEnqueue.add(Thread.currentThread());
            try {
                while (capacity == queue.size() || waitingEnqueue.peek() != Thread.currentThread()) {
                    wait();
                }
                waitingEnqueue.poll();
                queue.add(element);
                System.out.println("Element entered inside the queue: " + element);
                notifyAll();
            } catch(InterruptedException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    T dequeue() {
        synchronized (this) {
            waitingDequeue.add(Thread.currentThread());
            try {
                while(queue.isEmpty() || waitingDequeue.peek()!=Thread.currentThread()) {
                    wait();
                }
                waitingDequeue.poll();
                T element = queue.poll();
                System.out.println("Element removed from the queue.");
                notifyAll();
                return element;
            } catch(Exception e) {
                System.out.println(e.getMessage());
            }
        }
        return null;
    }

    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(10);
        FairBoundedBlockingQueue<Integer> obj = new FairBoundedBlockingQueue<>(10);
        for(int i=0;i<5;i++) {
            final int index = i;
            executorService.submit(() -> {
                obj.enqueue(index);
            });
            executorService.submit(() -> {
                obj.dequeue();
            });
        }

        executorService.shutdown();
        try {
            if(executorService.awaitTermination(10, TimeUnit.SECONDS)){
                System.out.println("All threads executed successfully");
            } else {
                System.out.println("Threads terminated to end program because of waiting more than 10 seconds");
            }
        } catch (InterruptedException e) {
            System.out.println(e.getMessage());
        }
        System.out.println("Program ended gracefully");
    }
}
