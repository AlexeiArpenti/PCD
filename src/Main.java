import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class Main extends JFrame {
    private final JTextField producerCount = new JTextField("3", 5);
    private final JTextField consumerCount = new JTextField("4", 5);
    private final JTextField itemsPerConsumer = new JTextField("2", 5);
    private final JTextField storeCapacity = new JTextField("5", 5);
    private final JTextArea output = new JTextArea();
    private final JButton startButton = new JButton("Начать");

    private Main() {
        super("Производители и потребители — вариант 2");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);

        JPanel settings = new JPanel(new GridLayout(2, 4, 8, 6));
        settings.setBorder(BorderFactory.createTitledBorder("Параметры варианта 2"));
        settings.add(new JLabel("Производители X"));
        settings.add(new JLabel("Потребители Y"));
        settings.add(new JLabel("Объектов на потребителя Z"));
        settings.add(new JLabel("Размер склада D"));
        settings.add(producerCount);
        settings.add(consumerCount);
        settings.add(itemsPerConsumer);
        settings.add(storeCapacity);

        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        startButton.addActionListener(event -> startSimulation());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(startButton);

        add(settings, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void startSimulation() {
        int x;
        int y;
        int z;
        int capacity;
        int totalDemand;
        try {
            x = positiveNumber(producerCount, "X");
            y = positiveNumber(consumerCount, "Y");
            z = positiveNumber(itemsPerConsumer, "Z");
            capacity = positiveNumber(storeCapacity, "D");
            if (capacity < 2) {
                throw new IllegalArgumentException("Размер склада D должен быть не меньше 2.");
            }
            totalDemand = Math.multiplyExact(y, z);
        } catch (ArithmeticException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Общее количество объектов слишком велико.",
                    "Некорректные параметры", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        } catch (IllegalArgumentException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Некорректные параметры", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        startButton.setEnabled(false);
        output.setText("");
        appendLog("Запуск: X=" + x + ", Y=" + y + ", Z=" + z + ", D=" + capacity
                + ". Все объекты — случайные нечетные числа от 1 до 19.\n");

        Store store = new Store(capacity, totalDemand, this::appendLog);
        List<Thread> workers = new ArrayList<>();
        for (int i = 1; i <= x; i++) {
            workers.add(new Producer(store, "Производитель №" + i));
        }
        for (int i = 1; i <= y; i++) {
            workers.add(new Consumer(store, "Потребитель №" + i, z));
        }
        for (Thread worker : workers) {
            worker.start();
        }

        Thread completionWatcher = new Thread(() -> {
            for (Thread worker : workers) {
                try {
                    worker.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    appendLog("Ожидание завершения потоков прервано.\n");
                    return;
                }
            }
            appendLog("Все потоки завершены.\n");
            SwingUtilities.invokeLater(() -> startButton.setEnabled(true));
        }, "Ожидание завершения");
        completionWatcher.start();
    }

    private int positiveNumber(JTextField field, String name) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value <= 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " должно быть положительным целым числом.");
        }
    }

    private void appendLog(String message) {
        SwingUtilities.invokeLater(() -> {
            output.append(message);
            output.setCaretPosition(output.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
