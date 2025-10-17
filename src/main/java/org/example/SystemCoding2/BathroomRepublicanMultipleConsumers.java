package org.example.SystemCoding2;

public class BathroomRepublicanMultipleConsumers {
    int bathroomState;//0->not occupied, 1->X gender, 2-> girl, 3 guy
    boolean isXWaiting;
    boolean isGirlWaiting;
    int numberOfStalls;
    int stallsOccupied;

    BathroomRepublicanMultipleConsumers(int numberOfStalls) {
        this.numberOfStalls = numberOfStalls;
        stallsOccupied = 0;
        bathroomState = 0;
        isXWaiting = false;
        isGirlWaiting = false;
    }

    void enterGuy() {
        synchronized (this) {
            while(bathroomState!=3 || stallsOccupied == numberOfStalls || isXWaiting || isGirlWaiting) {
                try {
                    isGirlWaiting = true;
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                isGirlWaiting = false;
            }
            System.out.println("Guy has entered the washroom");
            stallsOccupied++;
        }
    }

    void exitGuy() {
        synchronized (this) {
            if(bathroomState!=3) {
                System.out.println("[Invalid request] Washroom is not reserved for guys now");
                return;
            }
            System.out.println("Guys has exited the washroom");
            stallsOccupied--;
            if(stallsOccupied==0)
                notifyAll();
        }
    }

    void enterGirl() {
        synchronized (this) {
            while(bathroomState!=2 || stallsOccupied == numberOfStalls || isXWaiting) {
                try {
                    isXWaiting = true;
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                isXWaiting = false;
            }
            System.out.println("Girl has entered the washroom");
            stallsOccupied++;
        }
    }

    void exitGirl() {
        synchronized (this) {
            if(bathroomState!=2) {
                System.out.println("[Invalid request] Washroom is not reserved for girls now");
                return;
            }
            System.out.println("Girl has exited the washroom");
            stallsOccupied--;
            if(stallsOccupied==0)
                notifyAll();
        }
    }

    void enterXGender() {
        synchronized (this) {
            while(bathroomState!=1 || stallsOccupied == numberOfStalls) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            System.out.println("X has entered the washroom");
            stallsOccupied++;
        }
    }

    void exitXGender() {
        synchronized (this) {
            if(bathroomState!=3) {
                System.out.println("[Invalid request] Washroom is not reserved for X now");
                return;
            }
            System.out.println("X has exited the washroom");
            stallsOccupied--;
            if(stallsOccupied==0)
                notifyAll();
        }
    }
}

