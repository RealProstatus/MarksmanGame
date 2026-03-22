package org.example.marksmangame.threads;

import org.example.marksmangame.model.Arrow;
import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.model.Target;

import java.util.List;

public class GameLogicThread extends Thread {
    private final GameModel model;

    public GameLogicThread(GameModel model) {
        this.model = model;
        setDaemon(true);
        setName("marksman-game-logic");
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            model.updateAll();
            checkCollisions();
            model.cleanUpArrows();

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                interrupt();
                break;
            }
        }
    }

    private void checkCollisions() {
        List<Arrow> arrows = model.getArrowsSnapshot();
        List<Target> targets = model.getTargetsSnapshot();

        for (Arrow arrow : arrows) {
            if (!arrow.isActive()) {
                continue;
            }

            double arrowTipX = arrow.getX() + arrow.getWidth();
            double arrowY = arrow.getY();

            for (Target target : targets) {
                double dx = arrowTipX - target.getX();
                double dy = arrowY - target.getY();
                double distanceSquared = dx * dx + dy * dy;
                double radiusSquared = target.getRadius() * target.getRadius();

                if (distanceSquared < radiusSquared) {
                    model.addScore(target.getPoints());
                    arrow.setActive(false);
                    break;
                }
            }
        }
    }
}
