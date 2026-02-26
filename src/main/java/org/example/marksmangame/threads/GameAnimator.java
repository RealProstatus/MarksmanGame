package org.example.marksmangame.threads;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.marksmangame.model.Arrow;
import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.model.Target;
import org.example.marksmangame.view.StatsPanel;

import java.util.List;

public class GameAnimator extends AnimationTimer {
    private final GameModel model;
    private final Canvas canvas;
    private final StatsPanel statsPanel;
    private final GraphicsContext gc;

    public GameAnimator(GameModel model, Canvas canvas, StatsPanel statsPanel) {
        this.model = model;
        this.canvas = canvas;
        this.statsPanel = statsPanel;
        this.gc = canvas.getGraphicsContext2D();
    }

    @Override
    public void handle(long now) {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        drawGuides();

        List<Target> targets = model.getTargetsSnapshot();
        List<Arrow> arrows = model.getArrowsSnapshot();

        // Рисуем мишени
        for (Target t : targets) {
            gc.setFill(Color.RED);
            gc.fillOval(t.getX() - t.getRadius(), t.getY() - t.getRadius(), t.getRadius() * 2, t.getRadius() * 2);
            // Для наглядности: контур
            gc.setStroke(Color.DARKRED);
            gc.strokeOval(t.getX() - t.getRadius(), t.getY() - t.getRadius(), t.getRadius() * 2, t.getRadius() * 2);
        }

        // Рисуем стрелы
        gc.setFill(Color.BLACK);
        for (Arrow a : arrows) {
            if (a.isActive()) {
                // Рисуем стрелу как линию с наконечником
                gc.setLineWidth(2);
                gc.strokeLine(a.getX(), a.getY(), a.getX() + a.getWidth(), a.getY());
            }
        }

        // Обновляем статистику
        statsPanel.updateStats(model.getScore(), model.getShots());
    }

    private void drawGuides() {
        gc.setStroke(Color.LIGHTGRAY.deriveColor(0, 1, 1, 0.5));
        gc.setLineWidth(1);
        for (Target t : model.getTargetsSnapshot()) {
            gc.strokeLine(t.getX(), 0, t.getX(), canvas.getHeight());
        }
    }
}
