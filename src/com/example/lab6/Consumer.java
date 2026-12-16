package com.example.lab6;

import java.util.concurrent.Phaser;

public class Consumer implements Runnable {
    private final String name;
    private final Store store;
    private final Phaser phaser;

    public Consumer(String name, Store store, Phaser phaser) {
        this.name = name;
        this.store = store;
        this.phaser = phaser;
    }

    @Override

    public void run() {
        while (!store.isDone() && !phaser.isTerminated()) {
            if (phaser.getPhase() % 2 == 1) {
                while (!store.isDone() && store.tryConsume(name)) {
                    Thread.yield();
                }
            }
            phaser.arriveAndAwaitAdvance();
        }
        phaser.arriveAndDeregister();
    }
}
