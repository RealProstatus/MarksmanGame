package org.example.marksmangame.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import org.example.marksmangame.client.BClientModel;
import org.example.marksmangame.client.ClientGameModel;
import org.example.marksmangame.client.GameClientConnection;
import org.example.marksmangame.model.GameBounds;
import org.example.marksmangame.net.protocol.GamePhase;
import org.example.marksmangame.net.protocol.GameSnapshot;
import org.example.marksmangame.net.protocol.PlayerState;
import org.example.marksmangame.net.protocol.Req;
import org.example.marksmangame.net.protocol.TypeMsg;
import org.example.marksmangame.observer.IEvent;
import org.example.marksmangame.server.GameServer;
import org.example.marksmangame.threads.GameAnimator;
import org.example.marksmangame.view.GameFieldCanvas;
import org.example.marksmangame.view.ShootingZoneController;
import org.example.marksmangame.view.StatsPanelController;

import java.io.IOException;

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
    private Button btnDisconnect;

    private final ClientGameModel model = BClientModel.getModel();
    private GameAnimator animator;

    @FXML
    public void initialize() {
        model.addObserver(this);
        shootingZoneController.setOnShotCallback(this::handleShot);

        animator = new GameAnimator(model, gameField);
        animator.start();

        refreshUi();
    }

    @FXML
    void connectToServer() {
        String playerName = playerNameField.getText() == null ? "" : playerNameField.getText().trim();
        if (playerName.isEmpty()) {
            model.setLocalStatusMessage("\u0412\u0432\u0435\u0434\u0438\u0442\u0435 \u0438\u043c\u044f \u0438\u0433\u0440\u043e\u043a\u0430.");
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
    void markReady() {
        model.sendRequest(new Req(TypeMsg.READY));
    }

    @FXML
    void requestPause() {
        model.sendRequest(new Req(TypeMsg.PAUSE));
    }

    @FXML
    void disconnectFromServer() {
        model.sendRequest(new Req(TypeMsg.DISCONNECT));
        model.disconnectLocal("\u0412\u044b \u043e\u0442\u043a\u043b\u044e\u0447\u0438\u043b\u0438\u0441\u044c \u043e\u0442 \u0441\u0435\u0440\u0432\u0435\u0440\u0430.");
    }

    @Override
    public void event() {
        Platform.runLater(this::refreshUi);
    }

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

    private void refreshUi() {
        GameSnapshot snapshot = model.getSnapshot();
        PlayerState localPlayer = model.getLocalPlayerState();

        playerNameField.setDisable(model.isConnected() || model.isConnectionPending());
        btnConnect.setDisable(model.isConnected() || model.isConnectionPending());
        btnDisconnect.setDisable(!model.isConnected() && !model.isConnectionPending());
        btnPause.setDisable(!model.isConnected() || snapshot.getPhase() != GamePhase.RUNNING);
        btnReady.setDisable(!isReadyActionAvailable(snapshot, localPlayer));

        statsPanelController.render(snapshot, model.getPlayerName(), model.getResolvedStatusMessage(), model.isConnected());
    }

    private boolean isReadyActionAvailable(GameSnapshot snapshot, PlayerState localPlayer) {
        if (!model.isConnected()) {
            return false;
        }

        if (snapshot.getPhase() == GamePhase.RUNNING) {
            return false;
        }

        return localPlayer == null || !localPlayer.isReady();
    }
}
