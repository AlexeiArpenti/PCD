import java.util.ArrayDeque;
import java.util.Deque;

public class Store {
    private final Deque<Integer> stock = new ArrayDeque<>();
    private final int capacity;
    private final int totalDemand;
    private final java.util.function.Consumer<String> logger;
    private int consumedCount;
    private int producedCount;

    public Store(int capacity, int totalDemand, java.util.function.Consumer<String> logger) {
        this.capacity = capacity;
        this.totalDemand = totalDemand;
        this.logger = logger;
    }

    public synchronized boolean putBatch(String producer, int first, int second)
            throws InterruptedException {
        if (producedCount >= totalDemand) {
            return false;
        }

        int batchSize = Math.min(2, totalDemand - producedCount);
        while (producedCount < totalDemand && stock.size() + batchSize > capacity) {
            log(producer + ": недостаточно места для партии из " + batchSize
                    + " объектов, ожидание.\n");
            wait();
        }
        if (producedCount >= totalDemand) {
            return false;
        }
        stock.addLast(first);
        if (batchSize == 2) {
            stock.addLast(second);
        }
        producedCount += batchSize;
        log(producer + " произвел партию из " + batchSize + " объектов: " + first
                + (batchSize == 2 ? " и " + second : "") + ".\n");
        printStock();
        notifyAll();
        return producedCount < totalDemand;
    }

    public synchronized int get(String consumer) throws InterruptedException {
        while (stock.isEmpty()) {
            log(consumer + ": склад пуст, ожидание объекта.\n");
            wait();
        }

        int item = stock.removeLast();
        consumedCount++;
        log(consumer + " взял со склада объект: " + item + " ("
                + consumedCount + " из " + totalDemand + ").\n");
        printStock();
        notifyAll();
        return item;
    }

    synchronized void log(String message) {
        logger.accept(message);
    }

    private void printStock() {
        if (stock.isEmpty()) {
            log("Склад пуст.\n");
        } else {
            log("На складе " + stock.size() + " объектов: " + stock + "\n");
            if (stock.size() == capacity) {
                log("Склад полон.\n");
            }
        }
    }
}
