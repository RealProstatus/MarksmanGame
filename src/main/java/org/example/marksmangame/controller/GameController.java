package org.example.marksmangame.controller;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.example.marksmangame.factory.TargetFactory;
import org.example.marksmangame.model.Arrow;
import org.example.marksmangame.model.GameBounds;
import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.threads.GameAnimator;
import org.example.marksmangame.threads.GameLogicThread;
import org.example.marksmangame.view.GameFieldCanvas;
import org.example.marksmangame.view.ShootingZoneController;
import org.example.marksmangame.view.StatsPanelController;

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
        gameField.widthProperty().addListener((obs, oldWidth, newWidth) -> syncFieldSize());
        gameField.heightProperty().addListener((obs, oldHeight, newHeight) -> syncFieldSize());
        syncFieldSize();
    }

    @FXML
    void startGame() {
        stopLogicThread();
        stopAnimator();

        model.reset();
        model.setRunning(true);
        syncFieldSize();
        initializeTargets();
        startLogicThread();
        startAnimator();

        statsPanelController.updateStats(0, 0);
        setupButtonStates(true, true, false);
        btnPause.setText("Пауза");
    }

    @FXML
    void stopGame() {
        stopLogicThread();
        stopAnimator();

        model.setRunning(false);
        gameField.getGraphicsContext2D().clearRect(0, 0, gameField.getWidth(), gameField.getHeight());

        setupButtonStates(false, false, true);
        btnPause.setText("Пауза");
    }

    @FXML
    void togglePause() {
        if (!model.isRunning()) {
            return;
        }

        if (isGameLoopActive()) {
            stopLogicThread();
            btnPause.setText("Продолжить");
            return;
        }

        startLogicThread();
        btnPause.setText("Пауза");
    }

    private void handleShot(double clickY) {
        if (!model.isRunning() || !isGameLoopActive()) {
            return;
        }

        double startX = shootingZoneController.getRootPane().getWidth();
        if (startX <= 0) {
            startX = 60;
        }

        double speed = 12.0;
        Arrow arrow = new Arrow(startX, clickY, speed);
        model.addArrow(arrow);
    }

    private void setupButtonStates(boolean isRunning, boolean startDisabled, boolean pauseDisabled) {
        btnStart.setDisable(startDisabled);
        btnStop.setDisable(!isRunning);
        btnPause.setDisable(pauseDisabled);
    }

    private void syncFieldSize() {
        model.setFieldSize(gameField.getWidth(), gameField.getHeight());
    }

    private void initializeTargets() {
        GameBounds bounds = model.getFieldBounds();
        model.addTarget(TargetFactory.createNearTarget(bounds.width(), bounds.height()));
        model.addTarget(TargetFactory.createFarTarget(bounds.width(), bounds.height()));
    }

    private void startLogicThread() {
        logicThread = new GameLogicThread(model);
        logicThread.start();
    }

    private void stopLogicThread() {
        GameLogicThread thread = logicThread;
        logicThread = null;

        if (thread == null) {
            return;
        }

        thread.interrupt();
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean isGameLoopActive() {
        return logicThread != null && logicThread.isAlive();
    }

    private void startAnimator() {
        animator = new GameAnimator(model, gameField, statsPanelController);
        animator.start();
    }

    private void stopAnimator() {
        if (animator == null) {
            return;
        }

        animator.stop();
        animator = null;
    }
}
