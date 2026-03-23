package org.example.marksmangame.view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.marksmangame.net.protocol.GameSnapshot;
import org.example.marksmangame.net.protocol.PlayerState;

public class StatsPanelController {
    @FXML
    private Label connectionLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private VBox playersBox;

    public void render(GameSnapshot snapshot, String localPlayerName, String statusMessage, boolean connected) {
        connectionLabel.setText(connected
                ? "\u0418\u0433\u0440\u043e\u043a: " + localPlayerName
                : "\u0418\u0433\u0440\u043e\u043a \u043d\u0435 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d");
        statusLabel.setText(statusMessage == null ? "" : statusMessage);

        playersBox.getChildren().clear();
        if (snapshot.getPlayers().isEmpty()) {
            playersBox.getChildren().add(new Label("\u041f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u043d\u044b\u0445 \u0438\u0433\u0440\u043e\u043a\u043e\u0432 \u043f\u043e\u043a\u0430 \u043d\u0435\u0442."));
            return;
        }

        for (PlayerState player : snapshot.getPlayers()) {
            Label label = new Label(formatPlayer(player, localPlayerName));
            if (player.getName().equals(localPlayerName)) {
                label.setStyle("-fx-font-weight: bold; -fx-text-fill: #102a43;");
            } else {
                label.setStyle("-fx-text-fill: #243b53;");
            }
            playersBox.getChildren().add(label);
        }
    }

    private String formatPlayer(PlayerState player, String localPlayerName) {
        String prefix = player.getName().equals(localPlayerName) ? "\u0412\u044b" : player.getName();
        String readiness = player.isReady() ? "\u0433\u043e\u0442\u043e\u0432" : "\u0436\u0434\u0435\u0442";
        return prefix + " | \u043e\u0447\u043a\u0438: " + player.getScore()
                + " | \u0432\u044b\u0441\u0442\u0440\u0435\u043b\u044b: " + player.getShots()
                + " | " + readiness;
    }
}
