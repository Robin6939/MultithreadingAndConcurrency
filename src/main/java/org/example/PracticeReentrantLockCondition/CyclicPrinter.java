package org.example.PracticeReentrantLockCondition;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class CyclicPrinter {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition[] conds;
    private int turn = 0; // whose turn is it?

    CyclicPrinter(int n) {
        conds = new Condition[n];
        for (int i = 0; i < n; i++) {
            conds[i] = lock.newCondition();
        }
    }

    void print(int id, String text) throws InterruptedException {
        lock.lock();
        try {
            while (turn != id) {
                conds[id].await();
            }
            System.out.println(text);
            turn = (turn + 1) % conds.length; // pass turn
            conds[turn].signal();
        } finally {
            lock.unlock();
        }
    }
}