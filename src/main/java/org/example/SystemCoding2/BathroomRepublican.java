package org.example.SystemCoding2;

public class BathroomRepublican {
    int currentState = 0; //0 -> empty, 1 -> occupied by guys, 2 -> occupied by girls
    int capacity;
    int stallsOccupied;

    BathroomRepublican(int capacity) {
        this.capacity = capacity;
        this.stallsOccupied = 0;
    }

    void enterGirl() {
        synchronized (this) {
            while(currentState==1 || stallsOccupied==capacity) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            currentState = 2;
            stallsOccupied++;
            System.out.println("Girl entered the washroom | stalls occupied: "+stallsOccupied);
        }
    }

    void exitGirl() {
        synchronized (this) {
            if(currentState!=2) {
                System.out.println("[Invalid Request] The washroom is currently occupied by guys");
            } else {
                System.out.println("Girl exited the washroom");
                stallsOccupied--;
                if(stallsOccupied==0)
                    currentState=0;
                notifyAll();
            }
        }
    }

    void enterGuy() {
        synchronized (this) {
            while(currentState==2 || stallsOccupied>=capacity) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            currentState = 1;
            stallsOccupied++;
            System.out.println("Guy entered the washroom | stalls occupied: "+stallsOccupied);
        }
    }

    void exitGuy() {
        synchronized (this) {
            if(currentState!=1) {
                System.out.println("[Invalid Request] The washroom is currently occupied by girls");
            } else {
                System.out.println("Guy exited the washroom");
                stallsOccupied--;
                if(stallsOccupied==0)
                    currentState=0;
                notifyAll();
            }
        }
    }

    // ---------------- Main for demo ----------------
    public static void main(String[] args) {
        BathroomRepublican bathroom = new BathroomRepublican(2);

        Runnable girl = () -> {
            bathroom.enterGirl();
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            bathroom.exitGirl();
        };

        Runnable guy = () -> {
            bathroom.enterGuy();
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            bathroom.exitGuy();
        };

        Thread g1 = new Thread(girl, "Girl-1");
        Thread g2 = new Thread(girl, "Girl-2");
        Thread g3 = new Thread(girl, "Girl-3");

        Thread b1 = new Thread(guy, "Guy-1");
        Thread b2 = new Thread(guy, "Guy-2");
        Thread b3 = new Thread(guy, "Guy-3");

        g1.start(); g2.start(); g3.start();
        b1.start(); b2.start(); b3.start();

        try {
            g1.join(); g2.join(); g3.join();
            b1.join(); b2.join(); b3.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Demo finished.");
    }
}
