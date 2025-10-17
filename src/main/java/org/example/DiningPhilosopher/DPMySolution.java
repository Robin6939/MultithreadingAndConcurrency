//package org.example.DiningPhilosopher;
//
//import java.util.ArrayList;
//import java.util.Collection;
//import java.util.List;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.Semaphore;
//
//public class DPMySolution {
//    int numberOfPhilosophers;
//    List<Integer> timeTakenToConsumeMeal;
//    ExecutorService executor;
//
//    DPMySolution(int numberOfPhilosophers,  List<Integer> timeTakenToConsumeMeal) {
//        this.numberOfPhilosophers = numberOfPhilosophers;
//        this.timeTakenToConsumeMeal = timeTakenToConsumeMeal;
//        executor = Executors.newFixedThreadPool(numberOfPhilosophers);
//    }
//
//    void consumeMeal(int num) {
//        try {
//            System.out.println("Philosopher number " + num + " has started consuming meal...");
//            Thread.sleep(timeTakenToConsumeMeal.get(num));
//            System.out.println("Philosopher number " + num + " is done consuming meal...");
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    void run() {
//        List<Semaphore> fork = new ArrayList<>(numberOfPhilosophers);
//        for(int i = 0; i < numberOfPhilosophers; i++) { fork.add(i, new Semaphore(1)); }
//
//        for(int i = 1; i < numberOfPhilosophers; i+=2) {
//            final int num = i;
//            executor.submit(() -> {
//                try {
//                    fork.get(num-1).acquire();
//                    fork.get(num).acquire();
//                    consumeMeal(num);
//                    fork.get(num-1).release();
//                    fork.get(num).release();
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//            });
//        }
//
//        Thread.sleep(10);
//
//        for(int i = 0; i < numberOfPhilosophers; i+=2) {
//            final int num = i;
//            executor.submit(() -> {
//                try {
//                    fork.get((num-1)<0?(numberOfPhilosophers-1):(num-1)).acquire();
//                    fork.get(num).acquire();
//                    consumeMeal(num);
//                    fork.get((num-1)<0?(numberOfPhilosophers-1):(num-1)).release();
//                    fork.get(num).release();
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//            });
//        }
//    }
//}
