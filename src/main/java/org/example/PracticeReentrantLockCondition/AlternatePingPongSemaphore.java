package org.example.PracticeReentrantLockCondition;

import java.util.concurrent.Semaphore;

public class AlternatePingPongSemaphore {
    Semaphore ping = new Semaphore(1);
    Semaphore pong = new Semaphore(0);

    void printPing() {
        try {
            ping.acquire();
            System.out.println("Ping ");
            pong.release();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    void printPong() {
        try {
            pong.acquire();
            System.out.println("Pong ");
            ping.release();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
