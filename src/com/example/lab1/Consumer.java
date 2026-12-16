package com.example.lab1;

public class Consumer implements Runnable {
    private final Store store;
    private final int id;

    public Consumer(Store store, int id) {
        this.store = store;
        this.id = id;
    }

    @Override
    public void run() {
        for (int i = 1; i <= lab5.Z; i++) {
            if (!store.take(id, i)) {
                return;
            }
            Thread.yield();
        }
        store.log("[Потребитель №" + id + "] получил все " + lab5.Z + " чисел и завершил работу.");

    }
}
