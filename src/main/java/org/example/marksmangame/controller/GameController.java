package org.example.marksmangame.controller;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.example.marksmangame.model.Arrow;
import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.threads.GameAnimator;
import org.example.marksmangame.threads.GameLogicThread;
import org.example.marksmangame.view.*;

public class GameController {
    @FXML
    private GameFieldCanvas gameField;

    @FXML
    private StatsPanelController statsPanelController;
    @FXML
    private ShootingZoneController shootingZoneController;

    @FXML
    private Button btnStart;
    @FXML
    private Button btnPause;
    @FXML
    private Button btnStop;

    private final GameModel model = new GameModel();
    private GameLogicThread logicThread;
    private AnimationTimer animator;

    @FXML
    public void initialize() {
        setupButtonStates(false, false, true);
        shootingZoneController.setOnShotCallback(this::handleShot);
    }

    @FXML
    void startGame() {
        if (logicThread != null) logicThread.stopThread();
        if (animator != null) animator.stop();

        model.reset();
        model.setRunning(true);
        model.setPaused(false);

        statsPanelController.updateStats(0, 0);

        setupButtonStates(true, true, false);

        gameField.getParent().layout();
        double width = gameField.getWidth();
        double height = gameField.getHeight();

        // Защита от нулевых размеров
        if (width <= 0) width = 800;
        if (height <= 0) height = 600;

        logicThread = new GameLogicThread(model, width, height);
        logicThread.start();

        animator = new GameAnimator(model, gameField, statsPanelController);
        animator.start();
    }

    @FXML
    void stopGame() {
        if (logicThread != null) logicThread.stopThread();
        if (animator != null) animator.stop();

        model.setRunning(false);
        gameField.getGraphicsContext2D().clearRect(0, 0, gameField.getWidth(), gameField.getHeight());

        setupButtonStates(false, false, true);

        btnPause.setText("Пауза");
    }

    @FXML
    void togglePause() {
        model.setPaused(!model.isPaused());
        btnPause.setText(model.isPaused() ? "Продолжить" : "Пауза");
    }

    private void handleShot(double clickY) {
        if (!model.isRunning() || model.isPaused()) return;

        double startX = 60; //  Ширина ShootingZone
        double speed = 12.0;
        double fieldWidth = gameField.getWidth();

        Arrow arrow = new Arrow(startX, clickY, speed, fieldWidth);
        model.addArrow(arrow);
    }

    private void setupButtonStates(boolean isRunning, boolean startDisabled, boolean pauseDisabled) {
        btnStart.setDisable(startDisabled);
        btnStop.setDisable(!isRunning); // Stop активен только когда игра идет
        btnPause.setDisable(pauseDisabled);
    }
}
