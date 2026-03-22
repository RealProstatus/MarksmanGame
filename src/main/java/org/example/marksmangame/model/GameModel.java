package org.example.marksmangame.model;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class GameModel {
    private final ConcurrentLinkedDeque<Target> targets = new ConcurrentLinkedDeque<>();
    private final ConcurrentLinkedDeque<Arrow> arrows = new ConcurrentLinkedDeque<>();
    private final AtomicReference<List<Target>> targetsSnapshot = new AtomicReference<>(List.of());
    private final AtomicReference<List<Arrow>> arrowsSnapshot = new AtomicReference<>(List.of());

    private final AtomicInteger score = new AtomicInteger();
    private final AtomicInteger shots = new AtomicInteger();

    private volatile boolean isRunning = false;
    private volatile GameBounds fieldBounds = GameBounds.of(GameBounds.DEFAULT_WIDTH, GameBounds.DEFAULT_HEIGHT);

    public int getScore() {
        return score.get();
    }

    public int getShots() {
        return shots.get();
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void setRunning(boolean running) {
        this.isRunning = running;
    }

    public GameBounds getFieldBounds() {
        return fieldBounds;
    }

    public void setFieldSize(double width, double height) {
        GameBounds newBounds = GameBounds.of(width, height);
        fieldBounds = newBounds;

        for (Target target : targetsSnapshot.get()) {
            target.onFieldResized(newBounds);
        }
        for (Arrow arrow : arrowsSnapshot.get()) {
            arrow.onFieldResized(newBounds);
        }
    }

    public void addTarget(Target target) {
        target.onFieldResized(fieldBounds);
        targets.add(target);
        refreshTargetsSnapshot();
    }

    public void addArrow(Arrow arrow) {
        arrow.onFieldResized(fieldBounds);
        arrows.add(arrow);
        shots.incrementAndGet();
        refreshArrowsSnapshot();
    }

    public List<Target> getTargetsSnapshot() {
        return targetsSnapshot.get();
    }

    public List<Arrow> getArrowsSnapshot() {
        return arrowsSnapshot.get();
    }

    public void cleanUpArrows() {
        boolean removed = false;

        for (Arrow arrow : arrowsSnapshot.get()) {
            if (!arrow.isActive() && arrows.remove(arrow)) {
                removed = true;
            }
        }

        if (removed) {
            refreshArrowsSnapshot();
        }
    }

    public void updateAll() {
        GameBounds bounds = fieldBounds;
        for (Target target : targetsSnapshot.get()) {
            target.update(bounds);
        }
        for (Arrow arrow : arrowsSnapshot.get()) {
            arrow.update(bounds);
        }
    }

    public void addScore(int points) {
        score.addAndGet(points);
    }

    public void reset() {
        targets.clear();
        arrows.clear();
        refreshTargetsSnapshot();
        refreshArrowsSnapshot();
        score.set(0);
        shots.set(0);
        isRunning = false;
    }

    private void refreshTargetsSnapshot() {
        targetsSnapshot.set(List.copyOf(targets));
    }

    private void refreshArrowsSnapshot() {
        arrowsSnapshot.set(List.copyOf(arrows));
    }
}
