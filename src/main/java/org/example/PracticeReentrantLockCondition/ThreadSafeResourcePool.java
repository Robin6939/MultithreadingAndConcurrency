package org.example.PracticeReentrantLockCondition;

/*
Thread-safe Resource Pool

You have k identical resources (e.g., DB connections).

acquire() blocks if none are available.

release() returns a resource and wakes a waiting thread.
 */

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ThreadSafeResourcePool {
    int numberOfResources;
    AtomicInteger resourcesAlloted; //atomic integer here is redundant since we are inside the lock
    ReentrantLock lock;
    Condition freeResource;

    ThreadSafeResourcePool(int numberOfResources) {
        this.numberOfResources = numberOfResources;
        this.resourcesAlloted = new AtomicInteger(0);
        this.lock = new ReentrantLock();
        freeResource = lock.newCondition();
    }

    int acquire() {
        lock.lock();
        try {
            while (resourcesAlloted.get() == numberOfResources) {
                freeResource.await();
            }
            resourcesAlloted.incrementAndGet();
            return 1;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    void release() {
        lock.lock();
        try {
            resourcesAlloted.decrementAndGet();
            freeResource.signal();
        } finally {
            lock.unlock();
        }
    }
}
