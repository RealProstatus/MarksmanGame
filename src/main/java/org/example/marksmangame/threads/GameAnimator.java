package org.example.marksmangame.threads;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.marksmangame.model.Arrow;
import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.model.Target;
import org.example.marksmangame.view.GameFieldCanvas;
import org.example.marksmangame.view.StatsPanelController;

import java.util.List;

public class GameAnimator extends AnimationTimer {
    private final GameModel model;
    private final GameFieldCanvas canvas;
    private final StatsPanelController statsController;
    private final GraphicsContext gc;

    public GameAnimator(GameModel model, GameFieldCanvas canvas, StatsPanelController statsController) {
        this.model = model;
        this.canvas = canvas;
        this.statsController = statsController;
        this.gc = canvas.getGraphicsContext2D();
    }

    @Override
    public void handle(long now) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, width, height);

        List<Target> targets = model.getTargetsSnapshot();
        List<Arrow> arrows = model.getArrowsSnapshot();

        drawGuides(targets);

        for (Target target : targets) {
            gc.setFill(Color.RED);
            gc.fillOval(target.getX() - target.getRadius(), target.getY() - target.getRadius(),
                    target.getRadius() * 2, target.getRadius() * 2);
            gc.setStroke(Color.DARKRED);
            gc.strokeOval(target.getX() - target.getRadius(), target.getY() - target.getRadius(),
                    target.getRadius() * 2, target.getRadius() * 2);
        }

        gc.setFill(Color.PURPLE);
        gc.setLineWidth(2);
        for (Arrow arrow : arrows) {
            if (arrow.isActive()) {
                gc.strokeLine(arrow.getX(), arrow.getY(), arrow.getX() + arrow.getWidth(), arrow.getY());
            }
        }

        statsController.updateStats(model.getScore(), model.getShots());
    }

    private void drawGuides(List<Target> targets) {
        gc.setStroke(Color.LIGHTGRAY.deriveColor(0, 1, 1, 0.5));
        gc.setLineWidth(1);
        for (Target target : targets) {
            gc.strokeLine(target.getX(), 0, target.getX(), canvas.getHeight());
        }
    }
}
