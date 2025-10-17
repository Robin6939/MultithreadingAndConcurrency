package org.example.SystemCoding2;

import java.text.FieldPosition;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class FairReaderWriter<T> {
    List<T> list;
    int numberOfReaders;
    Queue<Thread> waitingReaders = new LinkedList<>();
    Queue<Thread> waitingWriters = new LinkedList<>();

    FairReaderWriter(List<T> list) {
        this.list = list;
        this.numberOfReaders = 0;
    }

    T read(int index) {
        waitingReaders.add(Thread.currentThread());
        synchronized(this) {
            while(Thread.currentThread() != waitingReaders.peek()) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            waitingReaders.poll();
            numberOfReaders++;
        }
        T value = list.get(index);
        System.out.println("Value of index: " + index + " has been fetched from the queue");
        synchronized(this) {
            numberOfReaders--;
            if(numberOfReaders==0)
                notifyAll();
        }
        return value;
    }

    void write(T value, int index) {
        waitingWriters.add(Thread.currentThread());
        synchronized(this) {
            while(numberOfReaders>0 || Thread.currentThread() != waitingWriters.peek()) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            waitingWriters.poll();
            list.set(index, value);
            notifyAll();
            System.out.println("List at index:" + index + " was updated to " + value);
        }
    }

    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(10);
        List<Integer> list = new ArrayList<>();
        list.add(0);
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(4);
        FairReaderWriter<Integer> obj = new FairReaderWriter<>(list);
        for(int i=0;i<5;i++) {
            final int index = i;
            executorService.submit(() -> {
                obj.read(index);
            });
            executorService.submit(() -> {
                obj.write(10, index);
            });
        }

        executorService.shutdown();
        try {
            if(executorService.awaitTermination(10, TimeUnit.SECONDS))
                System.out.println("All threads executed successfully");
            else
                System.out.println("Program terminated threads to end running since they took more than 10 seconds");
        } catch(Exception e) {
            System.out.println(e.getMessage());
        }
        System.out.println("The program ended gracefully");
    }
}
