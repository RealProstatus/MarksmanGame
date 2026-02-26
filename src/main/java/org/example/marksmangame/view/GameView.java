package org.example.marksmangame.view;

import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class GameView extends BorderPane {
    private final GameFieldCanvas gameField;
    private final ShootingZone shootingZone;
    private final StatsPanel statsPanel;

    private final Button btnStart = new Button("Начать игру");
    private final Button btnStop = new Button("Остановить");
    private final Button btnPause = new Button("Пауза");

    public GameView(double width, double height) {
        double fieldWidth = width - ShootingZone.WIDTH - 150; // 150 под статистику
        this.gameField = new GameFieldCanvas(fieldWidth, height);
        this.shootingZone = new ShootingZone(height);
        this.statsPanel = new StatsPanel();

        HBox centerBox = new HBox();
        centerBox.getChildren().addAll(shootingZone, gameField);
        HBox.setHgrow(gameField, Priority.ALWAYS);

        // Привязка размеров Canvas к размерам контейнера
        gameField.widthProperty().bind(centerBox.widthProperty().subtract(ShootingZone.WIDTH));
        gameField.heightProperty().bind(centerBox.heightProperty());

        setCenter(centerBox);
        setRight(statsPanel);

        HBox bottomBox = new HBox(15);
        bottomBox.setStyle("-fx-padding: 15; -fx-alignment: center; -fx-background-color: #eee;");

        // Стилизация кнопок
        String btnStyle = "-fx-font-size: 14px; -fx-padding: 8 15 8 15;";
        btnStart.setStyle(btnStyle);
        btnStop.setStyle(btnStyle);
        btnPause.setStyle(btnStyle);

        // Разделитель для красоты
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bottomBox.getChildren().addAll(btnStart, btnPause, btnStop, spacer);
        setBottom(bottomBox);

        btnStop.setDisable(true);
        btnPause.setDisable(true);
    }

    public GameFieldCanvas getGameField() {
        return gameField;
    }
    public ShootingZone getShootingZone() {
        return shootingZone;
    }
    public StatsPanel getStatsPanel() {
        return statsPanel;
    }
    public Button getBtnStart() {
        return btnStart;
    }
    public Button getBtnStop() {
        return btnStop;
    }
    public Button getBtnPause() {
        return btnPause;
    }
}
