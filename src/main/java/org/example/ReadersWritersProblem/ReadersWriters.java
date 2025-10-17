package org.example.ReadersWritersProblem;

import java.util.HashMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ReadersWriters<K, V> {
    private final HashMap<K, V> map = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition okToRead = lock.newCondition();
    private final Condition okToWrite = lock.newCondition();

    private int activeReaders = 0;   // number of readers currently reading
    private int waitingWriters = 0;  // number of writers waiting
    private boolean writerActive = false; // is a writer currently writing?

    public V read(K key) throws InterruptedException {
        lock.lock();
        try {
            // Readers must wait if a writer is active OR writers are waiting (fairness)
            while (writerActive || waitingWriters > 0) {
                okToRead.await();
            }
            activeReaders++;
        } finally {
            lock.unlock();
        }

        // --- do the actual read without holding the lock ---
        V value = map.get(key);

        lock.lock();
        try {
            activeReaders--;
            // If this was the last reader, wake up a writer
            if (activeReaders == 0) {
                okToWrite.signal();
            }
        } finally {
            lock.unlock();
        }
        return value;
    }

    public void write(K key, V value) throws InterruptedException {
        lock.lock();
        try {
            waitingWriters++;
            while (writerActive || activeReaders > 0) {
                okToWrite.await();
            }
            waitingWriters--;
            writerActive = true;
        } finally {
            lock.unlock();
        }

        // --- do the actual write without holding the lock ---
        map.put(key, value);

        lock.lock();
        try {
            writerActive = false;
            // Prefer readers to avoid starvation
            okToRead.signalAll();
            okToWrite.signal(); // in case writers are queued
        } finally {
            lock.unlock();
        }
    }
}
