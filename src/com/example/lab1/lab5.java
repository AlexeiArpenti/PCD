package com.example.lab1;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class lab5 extends Application {
    public static final int X = 3;
    public static final int Y = 4;
    public static final int Z = 2;
    public static final int D = 5;
    public static final int F = 2;
    public static final int TOTAL_OBJECTS = Y * Z;

    private TextArea logArea;
    private ProgressBar capacityBar;
    private Label statusLabel;
    private Button restartButton;
    private ExecutorService executor;

    @Override
    public void start(Stage stage) {
        statusLabel = new Label("Склад: 0 / " + D);
        capacityBar = new ProgressBar(0);
        capacityBar.setMaxWidth(Double.MAX_VALUE);

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setStyle("-fx-font-family: 'Consolas', monospace;");
        VBox.setVgrow(logArea, Priority.ALWAYS);

        restartButton = new Button("Перезапустить");
        restartButton.setOnAction(event -> startSimulation());

        VBox root = new VBox(8, statusLabel, capacityBar, logArea, restartButton);
        root.setPadding(new Insets(10));

        stage.setTitle("ЛР №5 - Вариант 2");
        stage.setScene(new Scene(root, 700, 520));
        stage.setOnCloseRequest(event -> shutdown());
        stage.show();

        startSimulation();
    }

    private void startSimulation() {
        shutdown();
        logArea.clear();
        restartButton.setDisable(true);

        Store store = new Store(this);
        executor = Executors.newFixedThreadPool(X + Y);

        for (int i = 1; i <= X; i++) {
            executor.execute(new Producer(store, i));
        }
        for (int i = 1; i <= Y; i++) {
            executor.execute(new Consumer(store, i));
        }

        executor.shutdown();

        Thread coordinator = new Thread(() -> {
            try {
                executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
                Platform.runLater(() -> restartButton.setDisable(false));
            } catch (InterruptedException e) {
                return;
            }
        }, "Координатор");
        coordinator.setDaemon(true);
        coordinator.start();
    }

    private void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    void updateUI(String message, int stockSize) {
        System.out.println(message);
        Platform.runLater(() -> {
            logArea.appendText(message + "\n");
            capacityBar.setProgress((double) stockSize / D);
            if (stockSize == 0) {
                statusLabel.setText("Склад: 0 / " + D + " (Склад пуст)");
            } else if (stockSize == D) {
                statusLabel.setText("Склад: " + D + " / " + D + " (Склад полон)");
            } else {
                statusLabel.setText("Склад: " + stockSize + " / " + D);
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
