package org.example;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class MultiRollerCoaster {

    private final int capacity;
    private final int numCars;

    // Per-ride shared state
    private int passengerCnt = 0;
    private int unboardCnt = 0;
    private final ReentrantLock lock = new ReentrantLock();

    // Passenger gate semaphores
    private final Semaphore load = new Semaphore(0);
    private final Semaphore unload = new Semaphore(0);
    private final Semaphore boarded = new Semaphore(0);
    private final Semaphore unboarded = new Semaphore(0);

    // Ordering semaphores — one per car
    private final Semaphore[] loadingArea;
    private final Semaphore[] unloadingArea;

    public MultiRollerCoaster(int capacity, int numCars) {
        this.capacity = capacity;
        this.numCars = numCars;

        loadingArea = new Semaphore[numCars];
        unloadingArea = new Semaphore[numCars];

        for (int i = 0; i < numCars; i++) {
            loadingArea[i] = new Semaphore(0);
            unloadingArea[i] = new Semaphore(0);
        }

        // Only Car 0 is allowed to enter loading/unloading first
        loadingArea[0].release();
        unloadingArea[0].release();
    }

    private int next(int i) {
        return (i + 1) % numCars;
    }

    public void passenger(int passengerId) throws InterruptedException {
        load.acquire();
        System.out.println("Passenger " + passengerId + " boarding...");

        lock.lock();
        passengerCnt++;
        if (passengerCnt == capacity) {
            boarded.release();
            passengerCnt = 0;
        }
        lock.unlock();

        unload.acquire();
        System.out.println("Passenger " + passengerId + " unboarding...");

        lock.lock();
        unboardCnt++;
        if (unboardCnt == capacity) {
            unboarded.release();
            unboardCnt = 0;
        }
        lock.unlock();
    }

    public void car(int carId) throws InterruptedException {
        // ── LOADING PHASE ──
        loadingArea[carId].acquire();
        System.out.println("Car " + carId + " ready to load...");
        load.release(capacity);
        boarded.acquire();
        System.out.println("Car " + carId + " all aboard!");
        loadingArea[next(carId)].release();

        // ── RIDE PHASE ──
        System.out.println("Car " + carId + " running...");

        // ── UNLOADING PHASE ──
        unloadingArea[carId].acquire();
        System.out.println("Car " + carId + " ready to unload...");
        unload.release(capacity);
        unboarded.acquire();
        System.out.println("Car " + carId + " all ashore!");
        unloadingArea[next(carId)].release();
    }
}
