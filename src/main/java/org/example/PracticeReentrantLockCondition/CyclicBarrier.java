package org.example.PracticeReentrantLockCondition;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class CyclicBarrier {
    // Print program over when all threads are done with their execution
    ReentrantLock lock;
    Condition firstPhase;
    int tasksToBeCompleted;
    int tasksCompleted;

    CyclicBarrier(int tasksToBeCompleted) {
        this.lock = new ReentrantLock();
        this.firstPhase = lock.newCondition();
        this.tasksToBeCompleted = tasksToBeCompleted;
        this.tasksCompleted = 0;
    }

    void startSecondPhase() {
        lock.lock();
        try {
            while(tasksCompleted < tasksToBeCompleted) {
                firstPhase.await();
            }
            executeSecondPhase();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock();
        }
    }

    void executeSecondPhase() {
        System.out.println("Executing Second Phase");
    }

    void startFirstPhase() {
        try {
            executeFirstPhase();
            lock.lock();
            tasksCompleted++;
            if(tasksCompleted == tasksToBeCompleted)  {
                firstPhase.signal();
            }
        } finally {
            lock.unlock();
        }
    }

    void executeFirstPhase() {
        System.out.println("Executing First Phase");
    }
}
