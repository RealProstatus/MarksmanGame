package org.example.marksmangame.threads;

import org.example.marksmangame.factory.TargetFactory;
import org.example.marksmangame.model.Arrow;
import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.model.Target;

public class GameLogicThread extends Thread {
    private final GameModel model;
    private volatile boolean running = true;
    private final double fieldWidth;
    private final double fieldHeight;

    public GameLogicThread(GameModel model, double fieldWidth, double fieldHeight) {
        this.model = model;
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
        setDaemon(true);
    }

    @Override
    public void run() {
        initTargets();
        while (running) {
            if (!model.isPaused()) {
                model.updateAll();
                checkCollisions();
                model.cleanUpArrows();
            }
            try { Thread.sleep(16); } catch (InterruptedException e) { break; }
        }
    }

    private void initTargets() {
        model.addTarget(TargetFactory.createNearTarget(fieldWidth * 0.5, fieldHeight));
        model.addTarget(TargetFactory.createFarTarget(fieldWidth * 0.8, fieldHeight));
    }

    private void checkCollisions() {
        synchronized (model) {
            for (Arrow arrow : model.getArrowsSnapshot()) {
                if (!arrow.isActive()) continue;

                double arrowTipX = arrow.getX() + arrow.getWidth();
                double arrowY = arrow.getY();

                for (Target target : model.getTargetsSnapshot()) {
                    double dx = arrowTipX - target.getX();
                    double dy = arrowY - target.getY();
                    double distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance < target.getRadius()) {
                        model.addScore(target.getPoints());
                        arrow.setActive(false);
                    }
                }
            }
        }
    }

    public void stopThread() { this.running = false; }
}
