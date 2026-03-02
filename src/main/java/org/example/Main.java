package org.example;

public class Main {
    public static void main(String[] args) {
        int capacity = 4;
        int totalPassengers = 12;
        int totalRides = totalPassengers / capacity;

        RollerCoaster rollerCoaster = new RollerCoaster(capacity);

        Thread carThread = new Thread(() -> {
            try {
                for (int i = 1; i <= totalRides; i++) {
                    System.out.println("\n=== Ride " + i + " Starting ===");
                    rollerCoaster.car();
                    System.out.println("=== Ride " + i + " Complete ===");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Passenger threads
        Thread[] passengers = new Thread[totalPassengers];
        for (int i = 0; i < totalPassengers; i++) {
            final int passengerId = i + 1;
            passengers[i] = new Thread(() -> {
                try {
                    rollerCoaster.passenger(passengerId);
                    System.out.println("Passenger " + passengerId + " done.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // Start all passengers first, then car
        for (Thread p : passengers) p.start();
        carThread.start();

        // Wait for all to finish
        try {
            for (Thread p : passengers) p.join();
            carThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nAll rides complete!");
    }
}
