package org.example.marksmangame.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.marksmangame.client.BClientModel;
import org.example.marksmangame.client.ClientGameModel;
import org.example.marksmangame.client.GameClientConnection;
import org.example.marksmangame.model.GameBounds;
import org.example.marksmangame.net.protocol.*;
import org.example.marksmangame.observer.IEvent;
import org.example.marksmangame.server.GameServer;
import org.example.marksmangame.threads.GameAnimator;
import org.example.marksmangame.view.GameFieldCanvas;
import org.example.marksmangame.view.ShootingZoneController;
import org.example.marksmangame.view.StatsPanelController;

import java.io.IOException;
import java.util.List;

public class GameController implements IEvent {
    @FXML
    private GameFieldCanvas gameField;

    @FXML
    private StatsPanelController statsPanelController;

    @FXML
    private ShootingZoneController shootingZoneController;

    @FXML
    private TextField playerNameField;

    @FXML
    private Button btnConnect;

    @FXML
    private Button btnReady;

    @FXML
    private Button btnPause;

    @FXML
    private Button btnLeaderboard;

    @FXML
    private Button btnDisconnect;

    private final ClientGameModel model = BClientModel.getModel();
    private GameAnimator animator;

    @FXML
    // Wire the view once and let observer updates drive the rest
    public void initialize() {
        model.addObserver(this);
        shootingZoneController.setOnShotCallback(this::handleShot);

        animator = new GameAnimator(model, gameField);
        animator.start();

        refreshUi();
    }

    @FXML
    // Connect only creates transport and sends a command; the server decides everything else
    void connectToServer() {
        String playerName = playerNameField.getText() == null ? "" : playerNameField.getText().trim();
        if (playerName.isEmpty()) {
            model.setLocalStatusMessage("Enter a player name");
            return;
        }

        try {
            GameClientConnection connection = new GameClientConnection("localhost", GameServer.PORT, model);
            model.beginConnection(playerName, connection);
            connection.sendReq(Req.connect(playerName));
        } catch (IOException e) {
            model.handleConnectionClosed(e.getMessage());
        }
    }

    @FXML
    // Ready is just a command ping; the server decides if the round can actually start
    void markReady() {
        model.sendRequest(new Req(TypeMsg.READY));
    }

    @FXML
    // Pause is server-owned too, so the client only asks for it
    void requestPause() {
        model.sendRequest(new Req(TypeMsg.PAUSE));
    }

    @FXML
    void requestLeaderboard() {
        model.sendRequest(new Req(TypeMsg.LEADERBOARD_REQUEST));
    }

    @FXML
    // Clear local UI state right away, then close the socket
    void disconnectFromServer() {
        model.sendRequest(new Req(TypeMsg.DISCONNECT));
        model.disconnectLocal("You disconnected from the server");
    }

    @Override
    // Socket threads are not the FX thread, so jump back before touching controls
    public void event() {
        Platform.runLater(() -> {
            List<LeaderboardEntry> lb = model.consumeLeaderboard();
            if (lb != null) showLeaderboardPopup(lb);
            refreshUi();
        });
    }

    // Clicks come in canvas pixels, but the server expects logical field coordinates
    private void handleShot(double clickY) {
        if (!model.canShoot()) {
            return;
        }

        GameSnapshot snapshot = model.getSnapshot();
        double logicalHeight = snapshot.getFieldHeight() > 0 ? snapshot.getFieldHeight() : GameBounds.DEFAULT_HEIGHT;
        double canvasHeight = gameField.getHeight() > 0 ? gameField.getHeight() : logicalHeight;
        double shotY = clickY * logicalHeight / canvasHeight;

        model.sendRequest(Req.shot(shotY));
    }

    // Keep the buttons honest so the UI mirrors what the server currently allows
    private void refreshUi() {
        GameSnapshot snapshot = model.getSnapshot();
        PlayerState localPlayer = model.getLocalPlayerState();

        playerNameField.setDisable(model.isConnected() || model.isConnectionPending());
        btnConnect.setDisable(model.isConnected() || model.isConnectionPending());
        btnDisconnect.setDisable(!model.isConnected() && !model.isConnectionPending());
        btnPause.setDisable(!model.isConnected() || snapshot.getPhase() != GamePhase.RUNNING);
        btnReady.setDisable(!isReadyActionAvailable(snapshot, localPlayer));
        btnLeaderboard.setDisable(!model.isConnected());

        statsPanelController.render(snapshot, model.getPlayerName(), model.getResolvedStatusMessage(), model.isConnected());
    }

    // Ready makes sense only outside a live round and before the player is already ready
    private boolean isReadyActionAvailable(GameSnapshot snapshot, PlayerState localPlayer) {
        if (!model.isConnected()) {
            return false;
        }

        if (snapshot.getPhase() == GamePhase.RUNNING) {
            return false;
        }

        return localPlayer == null || !localPlayer.isReady();
    }

    private void showLeaderboardPopup(List<LeaderboardEntry> lb) {
        Stage stage = new Stage();
        stage.setTitle("Таблица лидеров");

        VBox vbox = new VBox(10);
        vbox.setStyle("-fx-padding: 20; -fx-background-color: white;");
        vbox.getChildren().add(new Label("Имя игрока\t| Победы"));
        vbox.getChildren().add(new Label("-------------------------"));

        for (LeaderboardEntry entry : lb) {
            vbox.getChildren().add(new Label(entry.getName() + "\t\t| " + entry.getWins()));
        }

        stage.setScene(new Scene(vbox, 300, 400));

        // Когда игрок закрывает окно, мы автоматически жмем за него "Ready" для возобновления игры
        stage.setOnCloseRequest(e -> markReady());

        stage.show();
    }
}
