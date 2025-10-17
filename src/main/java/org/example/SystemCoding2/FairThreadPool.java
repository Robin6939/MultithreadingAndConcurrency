package org.example.SystemCoding2;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.RejectedExecutionException;

public class FairThreadPool {
    private final int nWorkers;
    private final int capacity;
    private final Deque<Runnable> taskQ = new ArrayDeque<>();
    private final Thread[] workers;
    private boolean isShutdown = false; // guarded by this

    public FairThreadPool(int nWorkers, int capacity) {
        if (nWorkers <= 0 || capacity <= 0) throw new IllegalArgumentException("nWorkers and capacity must be > 0");
        this.nWorkers = nWorkers;
        this.capacity = capacity;
        this.workers = new Thread[nWorkers];

        for (int i = 0; i < nWorkers; i++) {
            final int id = i;
            workers[i] = new Thread(new Worker(), "FairPool-Worker-" + id);
            workers[i].start();
        }
    }

    /** Submit a task. FIFO fairness is preserved by always enqueuing at tail and workers polling from head. */
    public void submit(Runnable task) {
        if (task == null) throw new NullPointerException("task");
        synchronized (this) {
            if (isShutdown) throw new RejectedExecutionException("Pool is shut down");
            if (taskQ.size() >= capacity) throw new RejectedExecutionException("Queue is full");
            taskQ.addLast(task);       // FIFO enqueue
            this.notify();             // wake one worker
        }
    }

    /** Graceful shutdown: no new tasks accepted; workers drain the queue and then exit. Blocks until all workers finish. */
    public void shutdown() {
        // signal shutdown
        synchronized (this) {
            isShutdown = true;
            this.notifyAll(); // wake all workers so they can exit when queue is empty
        }
        // wait for workers
        for (Thread w : workers) {
            try {
                w.join();
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                // best-effort: continue waiting on others
            }
        }
    }

    /** Worker loop: wait for tasks; when available, take head (FIFO) and run outside the monitor. */
    private final class Worker implements Runnable {
        @Override public void run() {
            try {
                while (true) {
                    Runnable task;
                    synchronized (FairThreadPool.this) {
                        // wait until there is a task or shutdown with empty queue
                        while (taskQ.isEmpty() && !isShutdown) {
                            try {
                                FairThreadPool.this.wait();
                            } catch (InterruptedException ie) {
                                // ignore interrupts; pool controls lifecycle
                            }
                        }
                        if (taskQ.isEmpty() && isShutdown) {
                            // nothing left to do—exit
                            return;
                        }
                        task = taskQ.removeFirst(); // FIFO dequeue
                    }
                    // run outside synchronized to avoid blocking the pool
                    try {
                        task.run();
                    } catch (Throwable t) {
                        // swallow to keep worker alive; in prod you’d log this
                        System.err.println(Thread.currentThread().getName() + " task error: " + t);
                    }
                }
            } finally {
                // optional: hook for clean-up
            }
        }
    }

    // ---- Demo ----
    public static void main(String[] args) {
        FairThreadPool pool = new FairThreadPool(3, 5); // 3 workers, capacity 5

        int submitted = 0, rejected = 0;
        for (int i = 1; i <= 10; i++) {
            final int taskId = i;
            try {
                pool.submit(() -> {
                    System.out.println(Thread.currentThread().getName() + " running task " + taskId);
                    try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                });
                submitted++;
            } catch (RejectedExecutionException rex) {
                rejected++;
                System.out.println("Rejected task " + taskId + " -> " + rex.getMessage());
            }
        }

        System.out.println("Submitted: " + submitted + ", Rejected: " + rejected + " (expect ~5 rejected)");
        pool.shutdown();
        System.out.println("Pool shutdown complete.");
    }
}
