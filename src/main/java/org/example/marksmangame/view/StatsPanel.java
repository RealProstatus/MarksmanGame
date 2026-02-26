package org.example.marksmangame.view;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class StatsPanel extends VBox {
    private final Label scoreLabel = new Label("Счет: 0");
    private final Label shotsLabel = new Label("Выстрелы: 0");

    public StatsPanel() {
        setSpacing(10);
        setStyle("-fx-padding: 15; -fx-background-color: #f4f4f4; -fx-border-color: #ddd; -fx-border-width: 0 0 0 1;");
        scoreLabel.setFont(Font.font(16));
        shotsLabel.setFont(Font.font(16));
        getChildren().addAll(new Label("СТАТИСТИКА"), scoreLabel, shotsLabel);
    }

    public void updateStats(int score, int shots) {
        scoreLabel.setText("Счет: " + score);
        shotsLabel.setText("Выстрелы: " + shots);
    }
}

