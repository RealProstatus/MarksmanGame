package org.example.marksmangame.controller;

import javafx.animation.AnimationTimer;
import javafx.scene.input.MouseEvent;
import org.example.marksmangame.model.Arrow;
import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.threads.GameAnimator;
import org.example.marksmangame.threads.GameLogicThread;
import org.example.marksmangame.view.GameFieldCanvas;
import org.example.marksmangame.view.GameView;
import org.example.marksmangame.view.ShootingZone;

public class GameController {
    private final GameModel model;
    private final GameView view;

    private GameLogicThread logicThread;
    private AnimationTimer animator;

    public GameController(GameModel model, GameView view) {
        this.model = model;
        this.view = view;
        attachEventHandlers();
    }

    private void attachEventHandlers() {
        view.getBtnStart().setOnAction(e -> startGame());
        view.getBtnStop().setOnAction(e -> stopGame());
        view.getBtnPause().setOnAction(e -> togglePause());
        view.getShootingZone().setOnMouseClicked(this::handleShot);
    }

    private void startGame() {
        if (logicThread != null) logicThread.stopThread();
        if (animator != null) animator.stop();

        model.reset();
        model.setRunning(true);
        model.setPaused(false);

        view.getStatsPanel().updateStats(0, 0);
        view.getBtnStart().setDisable(true);
        view.getBtnStop().setDisable(false);
        view.getBtnPause().setDisable(false);

        GameFieldCanvas canvas = view.getGameField();

        view.layout();
        // Если размеры все еще 0, берем из свойств
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        logicThread = new GameLogicThread(model, width, height);
        logicThread.start();

        animator = new GameAnimator(model, canvas, view.getStatsPanel());
        animator.start();
    }

    private void stopGame() {
        if (logicThread != null) logicThread.stopThread();
        if (animator != null) animator.stop();

        model.setRunning(false);

        // Очистка экрана
        view.getGameField().getGraphicsContext2D().clearRect(0, 0,
                view.getGameField().getWidth(), view.getGameField().getHeight());

        view.getBtnStart().setDisable(false);
        view.getBtnStop().setDisable(true);
        view.getBtnPause().setDisable(true);
        view.getBtnPause().setText("Пауза");
    }

    private void togglePause() {
        model.setPaused(!model.isPaused());
        view.getBtnPause().setText(model.isPaused() ? "Продолжить" : "Пауза");
    }

    private void handleShot(MouseEvent event) {
        if (!model.isRunning() || model.isPaused()) return;

        double clickY = event.getY();
        double startX = ShootingZone.WIDTH;
        double speed = 12.0;
        double fieldWidth = view.getGameField().getWidth();

        Arrow arrow = new Arrow(startX, clickY, speed, fieldWidth);
        model.addArrow(arrow);
    }
}
