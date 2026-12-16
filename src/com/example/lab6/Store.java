package com.example.lab6;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.ReentrantLock;

public class Store {
    @FunctionalInterface
    public interface LogHandler {
        void log(String message, int size, String phase);
    }

    private final Deque<Integer> buffer;
    private final ReentrantLock lock = new ReentrantLock(true);
    private final int capacity;
    private final int targetCount;
    private final int[] values;
    private final LogHandler logger;
    private int producedTotal;
    private int consumedTotal;
    private volatile boolean done;

    public Store(int capacity, int targetCount, int[] values, LogHandler logger) {
        this.capacity = capacity;
        this.targetCount = targetCount;
        this.values = values.clone();
        this.logger = logger;
        this.buffer = new ArrayDeque<>(capacity);
    }

    public boolean tryProduce(String producerName) {
        lock.lock();
        try {
            if (producedTotal >= targetCount || buffer.size() == capacity) {
                return false;
            }

            int value = values[ThreadLocalRandom.current().nextInt(values.length)];
            buffer.addLast(value);
            producedTotal++;
            int size = buffer.size();
            logger.log(producerName + " произвел: " + value + " | Склад: " + size + "/" + capacity
                    + " | Всего произведено: " + producedTotal + "/" + targetCount, size, "FILL");
            if (size == capacity) {
                logger.log(">>> Склад полон (" + size + "/" + capacity + ") — переход к фазе DRAIN",
                        size, "Склад полон");
            }
            return true;
        } finally {
            lock.unlock();
        }
    }

    public boolean tryConsume(String consumerName) {
        lock.lock();
        try {
            if (consumedTotal >= targetCount || buffer.isEmpty()) {
                return false;
            }

            int value = buffer.removeFirst();
            consumedTotal++;
            int size = buffer.size();
            logger.log(consumerName + " потребил: " + value + " | Склад: " + size + "/" + capacity
                    + " | Всего потреблено: " + consumedTotal + "/" + targetCount, size, "DRAIN");
            if (buffer.isEmpty()) {
                logger.log("<<< Склад пуст (0/" + capacity + ") — переход к фазе FILL", 0, "Склад пуст");
                if (consumedTotal >= targetCount) {
                    done = true;
                }
            }
            return true;
        } finally {
            lock.unlock();
        }
    }

    public int getProducedTotal() {
        lock.lock();
        try {
            return producedTotal;
        } finally {
            lock.unlock();
        }
    }

    public int getConsumedTotal() {
        lock.lock();
        try {
            return consumedTotal;
        } finally {
            lock.unlock();
        }
    }

    public boolean isDone() {
        return done;
    }
}
