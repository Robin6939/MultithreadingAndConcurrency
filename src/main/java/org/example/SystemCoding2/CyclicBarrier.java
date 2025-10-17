package org.example.SystemCoding2;

public class CyclicBarrier {
    int numOfPhaseOneTasks;

    CyclicBarrier(int numOfPhaseOneTasks) {
        this.numOfPhaseOneTasks = numOfPhaseOneTasks;
    }

    void executePhaseTwo() {
        synchronized (this) {
            while(numOfPhaseOneTasks != 0) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            System.out.println("Getting the phase 2 tasks done");
        }
    }

    void executePhaseOne() {
        synchronized (this) {
            numOfPhaseOneTasks--;
            if(numOfPhaseOneTasks==0)
                notify();
            System.out.println("Phase one task completed");
        }

    }
}
