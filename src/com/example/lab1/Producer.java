package com.example.lab1;

public class Producer implements Runnable {
    private final Store store;
    private final int id;

    public Producer(Store store, int id) {
        this.store = store;
        this.id = id;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            if (!store.put(id)) {
                break;
            }
            Thread.yield();
        }
        store.log("[Производитель №" + id + "] завершил работу.");
    }
}
