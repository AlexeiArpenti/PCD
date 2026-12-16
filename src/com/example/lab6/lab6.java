package com.example.lab6;

import java.util.concurrent.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class lab6 extends Application {
    // Вариант №2: X=3 производителя, Y=4 потребителя, Z=45 объектов, D=5 склад
    private static final int X = 3, Y = 4, Z = 45, D = 5;
    private static final int[] ODDS = {1, 3, 5, 7, 9, 11, 13, 15, 17, 19};

    private final TextArea logArea = new TextArea();
    private final Button restartBtn = new Button("Перезапустить");
    private ExecutorService executor;
    private Phaser activePhaser;

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        logArea.setEditable(false);
        logArea.setStyle("-fx-font-family: 'Consolas', monospace;");
        VBox.setVgrow(logArea, Priority.ALWAYS);
        restartBtn.setOnAction(e -> startSimulation());

        VBox root = new VBox(8, logArea, restartBtn);
        root.setPadding(new Insets(10));
        stage.setTitle("ЛР №6 — Вариант 2 (Phaser + ReentrantLock, FILL → DRAIN)");
        stage.setScene(new Scene(root, 700, 500));
        stage.setOnCloseRequest(e -> {
            if (activePhaser != null) activePhaser.forceTermination();
            if (executor != null) executor.shutdownNow();
        });
        stage.show();
        startSimulation();
    }

    private void startSimulation() {
        logArea.clear();
        restartBtn.setDisable(true);

        Thread controller = new Thread(() -> {
            Store store = new Store(D, Z, ODDS, this::log);
            Phaser phaser = new Phaser(X + Y);
            activePhaser = phaser;
            executor = Executors.newFixedThreadPool(X + Y);

            for (int i = 1; i <= Math.max(X, Y); i++) {
                final int id = i;
                if (id <= X) executor.execute(new Producer("Производитель №" + id, store, phaser));
                if (id <= Y) executor.execute(new Consumer("Потребитель №" + id, store, phaser));
            }

            executor.shutdown();
            while (!executor.isTerminated()) Thread.yield();

            log("Готово: произведено " + store.getProducedTotal() + " и потреблено "
                    + store.getConsumedTotal() + " нечетных чисел в циклах FILL → DRAIN", 0, "ЗАВЕРШЕНО");
            Platform.runLater(() -> restartBtn.setDisable(false));
        });
        controller.start();
    }

    private void log(String msg, int size, String phaseText) {
        System.out.println(msg);
        Platform.runLater(() -> {
            logArea.appendText(msg + "\n");
        });
    }
}
