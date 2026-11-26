import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainWindow extends JFrame {

    private final JTextArea structureArea = new JTextArea();
    private final JTextArea resultArea = new JTextArea();

    public MainWindow() {
        setTitle("Лабораторная №2 — Вариант 2");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JButton mediumButton = new JButton("Средний уровень");
        JButton advancedButton = new JButton("Продвинутый уровень");
        JButton clearButton = new JButton("Очистить");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(mediumButton);
        buttons.add(advancedButton);
        buttons.add(clearButton);
        add(buttons, BorderLayout.NORTH);

        structureArea.setEditable(false);
        resultArea.setEditable(false);

        structureArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JScrollPane left = new JScrollPane(structureArea);
        JScrollPane right = new JScrollPane(resultArea);

        left.setBorder(BorderFactory.createTitledBorder("Структура потоков"));
        right.setBorder(BorderFactory.createTitledBorder("Результаты выполнения"));

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, left, right);

        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        mediumButton.addActionListener(e -> runMedium());
        advancedButton.addActionListener(e -> runAdvanced());

        clearButton.addActionListener(e -> {
            structureArea.setText("");
            resultArea.setText("");
        });
    }

    private void runMedium() {
        resultArea.setText(
                "СРЕДНИЙ УРОВЕНЬ\n\n");

        List<Thread> threads =
                SimpleThread.createThreads(false, resultArea);

        showStructure();

        for (Thread thread : threads) {
            thread.start();
            resultArea.append(
                    "Имя: " + thread.getName() +
                            " | Группа: " + thread.getThreadGroup().getName() +
                            " | Приоритет: " + thread.getPriority() + "\n");
        }
    }

    private void runAdvanced() {
        resultArea.setText(
                "ПРОДВИНУТЫЙ УРОВЕНЬ\n\nЗапуск потоков:\n\n");

        List<Thread> threads =
                SimpleThread.createThreads(true, resultArea);

        showStructure();

        for (Thread thread : threads) {
            thread.start();
        }
    }

    private void showStructure() {
        structureArea.setText(
                "Main\n" +
                        "├── G2\n" +
                        "│   ├── G4\n" +
                        "│   │   └── G1\n" +
                        "│   │       ├── Tha (1)\n" +
                        "│   │       ├── Thb (3)\n" +
                        "│   │       ├── Thc (8)\n" +
                        "│   │       └── Thd (3)\n" +
                        "│   └── ThA (1)\n" +
                        "├── G3\n" +
                        "│   ├── Th1 (4)\n" +
                        "│   ├── Th2 (3)\n" +
                        "│   └── Th3 (5)\n" +
                        "├── Th1 (3)\n" +
                        "└── Th2 (6)\n");
    }
}