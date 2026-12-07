import java.util.concurrent.ThreadLocalRandom;

public class Producer extends Thread {
    private final Store store;

    public Producer(Store store, String name) {
        super(name);
        this.store = store;
    }

    @Override
    public void run() {
        try {
            while (true) {
                if (!store.putBatch(getName(), randomOddNumber(), randomOddNumber())) {
                    return;
                }
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }

    private int randomOddNumber() {
        return ThreadLocalRandom.current().nextInt(10) * 2 + 1;
    }
}
