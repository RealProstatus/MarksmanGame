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

    // Rebuild the whole side panel from the latest snapshot; it is cheap and keeps the code simple
    public void render(GameSnapshot snapshot, String localPlayerName, String statusMessage, boolean connected) {
        connectionLabel.setText(connected
                ? "Player: " + localPlayerName
                : "Player not connected");
        statusLabel.setText(statusMessage == null ? "" : statusMessage);

        playersBox.getChildren().clear();
        if (snapshot.getPlayers().isEmpty()) {
            playersBox.getChildren().add(new Label("No connected players yet"));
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

    // Keep the player row compact but still show the bits the lab asks for
    private String formatPlayer(PlayerState player, String localPlayerName) {
        String prefix = player.getName().equals(localPlayerName) ? "You" : player.getName();
        String readiness = player.isReady() ? "ready" : "waiting";
        return prefix + " | score: " + player.getScore()
                + " | shots: " + player.getShots()
                + " | " + readiness;
    }
}
