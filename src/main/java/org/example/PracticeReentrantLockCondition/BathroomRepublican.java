package org.example.PracticeReentrantLockCondition;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BathroomRepublican {
    int washroomState; // 3 states -> 0 -> washroom is empty -> 1-> Male occupied, 2 -> female occupied
    Semaphore stalls;
    int numberOfStalls;
    int males;
    int females;
    ReentrantLock lock;
    Condition stallAvailability;
    Condition boysEntry;
    Condition girlsEntry;


    BathroomRepublican(int numberOfStalls) {
        stalls = new Semaphore(numberOfStalls);
        males = 0;
        females = 0;
        lock = new ReentrantLock();
        stallAvailability = lock.newCondition();
        boysEntry = lock.newCondition();
        girlsEntry = lock.newCondition();
    }

    void maleEnter(String name) {
        /*
        1st condition -> either the washroom is empty or it is occupied only by male gender
        2nd condition -> there should be an empty stall
         */
        lock.lock();
        try {
            while (washroomState == 2) {
                boysEntry.await();
            }
            while (!stalls.tryAcquire()) {
                stallAvailability.await();
            }
            System.out.println("Guy named "+name+" is using a bathroom stall");
            washroomState = 1;
            males++;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    void femaleEnter(String name) {
        lock.lock();
        try {
            while (washroomState == 1) {
                girlsEntry.await();
            }
            while (!stalls.tryAcquire()) {
                stallAvailability.await();
            }
            System.out.println("Girl named "+name+" is using a bathroom stall");
            washroomState = 2;
            females++;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    void maleExits() {
        lock.lock();
        if(washroomState!=1) {
            System.out.println("Invalid request");
            lock.unlock();
        }
        try {
            males--;
            if (males == 0)
                girlsEntry.signal();
            stalls.release();
            stallAvailability.signalAll();
            System.out.println("Guys exits");
        } finally {
            lock.unlock();
        }
    }

    void femaleExits() {
        lock.lock();
        if(washroomState!=2) {
            System.out.println("Invalid request");
            lock.unlock();
        }
        try {
            females--;
            if (females == 0)
                boysEntry.signal();
            stalls.release();
            stallAvailability.signalAll();
            System.out.println("Girl Exits");
        } finally {
            lock.unlock();
        }
    }
}

/*
When someone exits the washroom
should we first signal the availability of stalls
or should we first signal the availability of change of gender inside the washroom
 */
