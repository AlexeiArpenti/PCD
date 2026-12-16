package com.example.lab1;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Store {
    private final Deque<Integer> stock = new ArrayDeque<>(lab5.D);
    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition notEmpty = lock.newCondition();
    private final Condition spaceAvailable = lock.newCondition();
    private final lab5 app;

    private int producedCount;
    private int consumedCount;
    private boolean cancelled;
    private boolean reportPrinted;

    public Store(lab5 app) {
        this.app = app;
    }

    public boolean put(int producerId) {
        lock.lock();
        try {
            while (!cancelled && stock.size() + lab5.F > lab5.D) {
                log("[Производитель №" + producerId + "] недостаточно места для пары чисел. Ожидание...");
                spaceAvailable.await();
            }
            if (cancelled || consumedCount >= lab5.TOTAL_OBJECTS
                    || producedCount >= lab5.TOTAL_OBJECTS) {
                return false;
            }

            int first = 2 * (1 + (int) (Math.random() * 10));
            int second = 2 * (1 + (int) (Math.random() * 10));
            stock.addLast(first);
            stock.addLast(second);
            producedCount += lab5.F;

            log("[Производитель №" + producerId + "] произвел: " + first + ", " + second
                    + " | Всего произведено: " + producedCount
                    + " | На складе: " + stock.size() + "/" + lab5.D
                    + " -> " + stock);
            notEmpty.signalAll();
            return true;
        } catch (InterruptedException e) {
            cancelled = true;
            notEmpty.signalAll();
            spaceAvailable.signalAll();
            return false;
        } finally {
            lock.unlock();
        }
    }

    public boolean take(int consumerId, int number) {
        lock.lock();
        try {
            while (!cancelled && stock.isEmpty()) {
                log("[Потребитель №" + consumerId + "] склад пуст. Ожидание...");
                notEmpty.await();
            }
            if (cancelled || consumedCount >= lab5.TOTAL_OBJECTS) {
                return false;
            }

            int value = stock.removeFirst();
            consumedCount++;
            log("[Потребитель №" + consumerId + "] взял: " + value
                    + " (" + number + " из " + lab5.Z + ")"
                    + " | Всего потреблено: " + consumedCount
                    + " | На складе: " + stock.size() + "/" + lab5.D
                    + " -> " + stock);
            spaceAvailable.signalAll();
            return consumedCount <= lab5.TOTAL_OBJECTS;
        } catch (InterruptedException e) {
            cancelled = true;
            notEmpty.signalAll();
            spaceAvailable.signalAll();
            return false;
        } finally {
            lock.unlock();
        }
    }

    public boolean isFinished() {
        lock.lock();
        try {
            return consumedCount >= lab5.TOTAL_OBJECTS;
        } finally {
            lock.unlock();
        }
    }


    public void log(String message) {
        app.updateUI(message, stock.size());
    }
}
