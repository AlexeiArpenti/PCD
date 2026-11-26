import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class AdvancedThread extends Thread {

    private final JTextArea output;

    public AdvancedThread(ThreadGroup group, String name,
                          JTextArea output) {
        super(group, name);
        this.output = output;
    }

    @Override
    public void run() {
        String message =
                "Поток: " + getName() +
                        " | Группа: " + getThreadGroup().getName() +
                        " | Приоритет: " + getPriority() + "\n";

        System.out.print(message);

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                output.append(message);
            }
        });
    }
}