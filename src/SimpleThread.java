import javax.swing.JTextArea;
import java.util.ArrayList;
import java.util.List;

public class SimpleThread {

    public static List<Thread> createThreads(
            boolean advanced, JTextArea output) {

        List<Thread> threads = new ArrayList<>();

        ThreadGroup main = new ThreadGroup("Main");
        ThreadGroup g2 = new ThreadGroup(main, "G2");
        ThreadGroup g4 = new ThreadGroup(g2, "G4");
        ThreadGroup g1 = new ThreadGroup(g4, "G1");
        ThreadGroup g3 = new ThreadGroup(main, "G3");

        add(threads, g1, "Tha", 1, advanced, output);
        add(threads, g1, "Thb", 3, advanced, output);
        add(threads, g1, "Thc", 8, advanced, output);
        add(threads, g1, "Thd", 3, advanced, output);

        add(threads, g2, "ThA", 1, advanced, output);

        add(threads, g3, "Th1", 4, advanced, output);
        add(threads, g3, "Th2", 3, advanced, output);
        add(threads, g3, "Th3", 5, advanced, output);

        add(threads, main, "Th1", 3, advanced, output);
        add(threads, main, "Th2", 6, advanced, output);

        return threads;
    }

    private static void add(
            List<Thread> threads,
            ThreadGroup group,
            String name,
            int priority,
            boolean advanced,
            JTextArea output) {

        Thread thread = advanced ? new AdvancedThread(group, name, output) : new Thread(group, name);

        thread.setPriority(priority);
        threads.add(thread);
    }
}