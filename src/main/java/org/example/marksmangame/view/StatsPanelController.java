package org.example.marksmangame.view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class StatsPanelController {
    @FXML
    private Label scoreLabel;
    @FXML
    private Label shotsLabel;

    public void updateStats(int score, int shots) {
        scoreLabel.setText("Счет: " + score);
        shotsLabel.setText("Выстрелы: " + shots);
    }
}
