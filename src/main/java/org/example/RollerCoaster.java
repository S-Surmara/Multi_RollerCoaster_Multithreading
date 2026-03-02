package org.example;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class RollerCoaster {

    private int passengerCnt;
    private ReentrantLock lock;

    private int capacity;

    private Semaphore boarded;
    private Semaphore load;

    private Semaphore unload;
    private Semaphore unboarded;

    private int unboardCnt;

    public RollerCoaster(int capacity) {
        this.passengerCnt = 0;
        this.boarded = new Semaphore(0);
        this.capacity = capacity;
        lock = new ReentrantLock();
        load = new Semaphore(0);
        unload = new Semaphore(0);
        unboarded = new Semaphore(0);
        unboardCnt = 0;
    }
    public void passenger(int passengerId) throws InterruptedException{
        load.acquire();
        System.out.println("passenger " + passengerId + " boarding...");
        lock.lock();
        passengerCnt += 1;
        if(passengerCnt == this.capacity){
            boarded.release();
            passengerCnt = 0;
        }
        lock.unlock();
        unload.acquire();
        lock.lock();
        unboardCnt++;
        if(unboardCnt == capacity){
            unboarded.release();
            unboardCnt = 0;
        }
        lock.unlock();
    }

    public void car() throws InterruptedException{
        System.out.println("ready to load...");
        load.release(this.capacity);
        boarded.acquire();
        System.out.println("ready to run...");
        System.out.println("car is running...");
        System.out.println("ready to unload...");
        unload.release(this.capacity);
        unboarded.acquire();
    }
}
