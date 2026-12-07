package com.example.lab1;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    private static TextArea resultArea;
    private Button startButton;
    private final AtomicInteger completedComputations = new AtomicInteger();
    private volatile long appendedCharacterCount;
    @Override
    @SuppressWarnings("exports")
    public void start(Stage stage) {

        Label label = new Label("Вариант 2");

        startButton = new Button("Запустить");

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);

        startButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                startWork();
            }
        });

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));
        root.getChildren().addAll(label, startButton, resultArea);

        VBox.setVgrow(resultArea, Priority.ALWAYS);

        Scene scene = new Scene(root, 750, 550);

        stage.setTitle("Лабораторная работа 3");
        stage.setScene(scene);
        stage.show();
    }

    private void startWork() {

        startButton.setDisable(true);
        resultArea.setText("Массив:\n");

        int[] mas = new int[1568];

        Random random = new Random();

        for (int i = 0; i < mas.length; i++) {
            mas[i] = random.nextInt(100) + 1;
            resultArea.appendText(mas[i] + " ");
        }

        resultArea.appendText("\n\n");

        completedComputations.set(0);
        appendedCharacterCount = 0;

        Thread th2 = createWorker("Th2", new Uslovie2(mas), "Th2 : Alexei, Adriana\n", null);
        Thread th4 = createWorker("Th4", new Uslovie2(mas, 1000, 1567),
                "Th4 : CR-243\n", th2);
        Thread th1 = createWorker("Th1", new Uslovie1(mas), "Th1 : Arpenti, Bozul\n", th4);
        Thread th3 = createWorker("Th3", new Uslovie1(mas, 120, 690),
                "Th3 : Programare concurentă și distribuită\n", th1);
        th1.start();
        th2.start();
        th3.start();
        th4.start();

    }

    private Thread createWorker(String name, Runnable task, String studentInfo, Thread previousWorker) {
        return new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    task.run();
                } catch (RuntimeException e) {
                    System.err.println(name + " завершился с ошибкой: " + e.getMessage());
                } finally {
                    completedComputations.incrementAndGet();
                    while (completedComputations.get() < 4) {
                        Thread.yield();
                    }

                    boolean interrupted = false;
                    if (previousWorker != null) {
                        while (true) {
                            try {
                                previousWorker.join();
                                break;
                            } catch (InterruptedException e) {
                                interrupted = true;
                            }
                        }
                    }

                    printStudentInfo(studentInfo);

                    if (name.equals("Th3")) {
                        Platform.runLater(new Runnable() {
                            @Override
                            public void run() {
                                startButton.setDisable(false);
                            }
                        });
                    }
                }
            }
        }, name);
    }

    private void printStudentInfo(String info) {
        for (int i = 0; i < info.length(); i++) {
            long nextCharacter = appendedCharacterCount + 1;
            char character = info.charAt(i);
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    resultArea.appendText(String.valueOf(character));
                    appendedCharacterCount = nextCharacter;
                }
            });
            while (appendedCharacterCount < nextCharacter) {
                Thread.yield();
            }

            if (i < info.length() - 1) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

            }
        }
    }

    public static void printText(String text) {
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                resultArea.appendText(text);
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}