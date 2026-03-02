package org.example;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        int capacity = 3;
        int numCars = 3;
        int ridesPerCar = 2;
        int totalPassengers = capacity * numCars * ridesPerCar;

        MultiRollerCoaster rc = new MultiRollerCoaster(capacity, numCars);

        // Car threads
        Thread[] cars = new Thread[numCars];
        for (int i = 0; i < numCars; i++) {
            final int carId = i;
            cars[i] = new Thread(() -> {
                try {
                    for (int r = 0; r < ridesPerCar; r++) {
                        rc.car(carId);
                        System.out.println("Car " + carId + " ride complete.");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Passenger threads
        Thread[] passengers = new Thread[totalPassengers];
        for (int i = 0; i < totalPassengers; i++) {
            final int pid = i + 1;
            passengers[i] = new Thread(() -> {
                try {
                    rc.passenger(pid);
                    System.out.println("Passenger " + pid + " done.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        for (Thread p : passengers) p.start();
        for (Thread c : cars) c.start();
        for (Thread p : passengers) p.join();
        for (Thread c : cars) c.join();

        System.out.println("\nAll rides complete!");
    }
}

