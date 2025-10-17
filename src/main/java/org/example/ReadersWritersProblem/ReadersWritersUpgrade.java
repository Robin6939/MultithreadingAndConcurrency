package org.example.ReadersWritersProblem;

import java.util.HashMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ReadersWritersUpgrade<K, V> {
    private final HashMap<K, V> map;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition okToRead = lock.newCondition();
    private final Condition okToWrite = lock.newCondition();

    private int activeReaders = 0;   // number of readers currently reading
    private int waitingWriters = 0;  // number of writers waiting
    private boolean writerActive = false; // is a writer currently writing?

    private final V upgradeCondition;

    ReadersWritersUpgrade(V upgradeCondition, HashMap<K, V> map) {
        this.upgradeCondition = upgradeCondition;
        this.map = map;
    }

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
        Thread.sleep(100); //time taken to read so that we can have multiple readers

        lock.lock();
        try {
            activeReaders--;
            // either this reader wants to upgrade to writer
            if(value == upgradeCondition) {
                Condition upgradeTaskDone = lock.newCondition();

                new Thread(()-> {
                    write(key, upgradeCondition, true, upgradeTaskDone);
                }).start(); // something to be written so now the thread is queing for write
                upgradeTaskDone.await();
            }
            // or not | If this was the last reader, wake up a writer
            else if (activeReaders == 0) {
                okToWrite.signal();
            }
        } finally {
            lock.unlock();
        }
        return value;
    }

    public void write(K key, V value) {
        write(key, value, false, null);
    }

    public void write(K key, V value, boolean upgrade, Condition upgradeTaskDone) {
        lock.lock();
        try {
            waitingWriters++;
            while (writerActive || activeReaders > 0) {
                okToWrite.await();
            }
            waitingWriters--;
            writerActive = true;
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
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

            if(upgrade) {
                upgradeTaskDone.signal();
            }
        } finally {
            lock.unlock();
        }
    }
}
