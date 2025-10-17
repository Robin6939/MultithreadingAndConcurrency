package org.example.PracticeReentrantLockCondition;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/*
🪒 Problem Definition

There is one barber and a barber shop with limited chairs for waiting customers.
If there are no customers, the barber sleeps.
When a customer arrives:
If the barber is free, the customer wakes him up.
If the barber is busy and there are free chairs, the customer waits.
If there are no free chairs, the customer leaves.
The challenge: synchronize customers and barber using locks/conditions so the barber serves customers fairly without race conditions or deadlocks.
 */
public class SleepingBarberProblem {
    /*
    There are two states a barber can be in - Sleeping / Working
     */
    int numberOfChairs;
    int numberOfCustomers;
    ReentrantLock lock;
    Condition sleep, work;
    Semaphore chair;
    Condition barber;
    boolean barberBusy;
    SleepingBarberProblem(int numberOfChairs) {
        this.numberOfChairs = numberOfChairs;
        lock = new ReentrantLock();
        sleep = lock.newCondition();
        work = lock.newCondition();
        this.numberOfCustomers = 0;
        chair = new Semaphore(numberOfChairs);
        barber = lock.newCondition();
        this.barberBusy = false;
    }

    void enterCustomer(String name) {
        lock.lock();
        try {
            numberOfCustomers++;
            work.signal();
            if(chair.tryAcquire()) {
                while(barberBusy) {
                    barber.await();
                }
                barberBusy = true;
                System.out.println("Customer" + name + "is having a haircut");
            } else {
                numberOfCustomers--;
                System.out.println("Shop is operating at its max capacity. This customer" + name + "has to return");
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    void currentHaircutOver() {
        lock.lock();
        try {
            barberBusy = false;
            chair.release();
            barber.signal();
            numberOfCustomers--;
            if(numberOfCustomers == 0) {
                sleep.signal();
            }
        } finally {
            lock.unlock();
        }
    }

    void start() {
        lock.lock();
        try {
            while(true) {
                while (numberOfCustomers == 0) {
                    System.out.println("Barber is sleeping");
                    work.await();
                }
                while(numberOfCustomers != 0) {
                    System.out.println("Barber is working");
                    sleep.await();
                }
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

}
