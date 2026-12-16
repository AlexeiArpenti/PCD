package com.example.lab6;

import java.util.concurrent.Phaser;

public class Producer implements Runnable {
    private final String name;
    private final Store store;
    private final Phaser phaser;

    public Producer(String name, Store store, Phaser phaser) {
        this.name = name;
        this.store = store;
        this.phaser = phaser;
    }

    @Override

    public void run() {
        while (!store.isDone() && !phaser.isTerminated()) {
            if (phaser.getPhase() % 2 == 0) {
                while (!store.isDone() && store.tryProduce(name)) {
                    Thread.yield();
                }
            }
            phaser.arriveAndAwaitAdvance();
        }
        phaser.arriveAndDeregister();
    }
}
