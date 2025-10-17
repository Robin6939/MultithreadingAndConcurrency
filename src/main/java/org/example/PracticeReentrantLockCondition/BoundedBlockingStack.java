package org.example.PracticeReentrantLockCondition;

import java.util.Stack;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BoundedBlockingStack<T> {
    Stack<T> stack;
    ReentrantLock lock;
    Condition isFull = lock.newCondition();
    Condition isEmpty = lock.newCondition();
    int capacity;

    BoundedBlockingStack(Stack<T> stack, int capacity) {
        this.stack = stack;
        this.capacity = capacity;
        lock = new ReentrantLock();
    }

    void push(T element) {
        lock.lock();
        try {
            while (stack.size() == capacity) {
                isFull.await();
            }
            stack.push(element);
            isEmpty.signalAll();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock();
        }
    }

    T pop() {
        lock.lock();
        T element = null;
        try {
            while (stack.isEmpty()) {
                isEmpty.await();
            }
            element = stack.pop();
            isFull.signalAll();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock();
        }
        return element;
    }
}
