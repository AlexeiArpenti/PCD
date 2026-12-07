public class Consumer extends Thread {
    private final Store store;
    private final int itemsToConsume;

    public Consumer(Store store, String name, int itemsToConsume) {
        super(name);
        this.store = store;
        this.itemsToConsume = itemsToConsume;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < itemsToConsume; i++) {
                store.get(getName());
            }
            store.log(getName() + " удовлетворен и завершил работу.\n");
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
