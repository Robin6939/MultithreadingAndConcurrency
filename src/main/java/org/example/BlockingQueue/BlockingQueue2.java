package org.example.BlockingQueue;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BlockingQueue2<T> {

    private final int capacity;
    private final Queue<T> queue;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition(); // wait-set for consumers
    private final Condition notFull  = lock.newCondition(); // wait-set for producers

    public BlockingQueue2(int capacity) {
        this.capacity = capacity;
        this.queue = new LinkedList<>();
    }

    public void enqueue(T item) throws InterruptedException {
        lock.lock();
        try {
            while (queue.size() == capacity) {
                notFull.await();  // release lock, wait until signalled
            }
            queue.offer(item);
            // Signal only consumers (no need to wake up producers)
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    public T dequeue() throws InterruptedException {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                notEmpty.await();  // release lock, wait until signalled
            }
            T item = queue.poll();
            // Signal only producers (no need to wake up consumers)
            notFull.signal();
            return item;
        } finally {
            lock.unlock();
        }
    }

    public T peek() {
        lock.lock();
        try {
            return queue.peek();
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        int size = queue.size();
        lock.unlock();
        return size;
    }
}
