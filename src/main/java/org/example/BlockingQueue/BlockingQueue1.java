package org.example.BlockingQueue;

import java.util.LinkedList;
import java.util.Queue;

public class BlockingQueue1<T> {

    int size;
    Queue<T> queue;

    BlockingQueue1(int size) {
        this.size = size;
        this.queue = new LinkedList<>();
    }

    public synchronized void enqueue(T item) {
        while(queue.size()==size){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        queue.offer(item);
        notifyAll();
    }

    public synchronized T dequeue() {
        while(queue.isEmpty()){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        T toReturn = queue.poll();
        notifyAll();
        return toReturn;
    }
}
