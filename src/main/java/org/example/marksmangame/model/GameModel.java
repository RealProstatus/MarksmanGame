package org.example.marksmangame.model;

import java.util.ArrayList;
import java.util.List;

public class GameModel {
    private final List<Target> targets = new ArrayList<>();
    private final List<Arrow> arrows = new ArrayList<>();

    private int score = 0;
    private int shots = 0;

    private volatile boolean isPaused = false;
    private volatile boolean isRunning = false;

    public synchronized int getScore() { return score; }
    public synchronized int getShots() { return shots; }
    public boolean isPaused() { return isPaused; }
    public boolean isRunning() { return isRunning; }

    public void setPaused(boolean paused) { this.isPaused = paused; }
    public void setRunning(boolean running) { this.isRunning = running; }

    public synchronized void addTarget(Target target) { targets.add(target); }

    public synchronized void addArrow(Arrow arrow) {
        arrows.add(arrow);
        shots++;
    }

    public synchronized List<Target> getTargetsSnapshot() {
        return new ArrayList<>(targets);
    }
    public synchronized List<Arrow> getArrowsSnapshot() {
        return new ArrayList<>(arrows);
    }

    public synchronized void cleanUpArrows() { arrows.removeIf(arrow -> !arrow.isActive()); }

    public synchronized void updateAll() {
        if (isPaused) return;
        for (Target t : targets) t.update();
        for (Arrow a : arrows) a.update();
    }

    public synchronized void addScore(int points) {
        this.score += points;
    }

    public synchronized void reset() {
        targets.clear();
        arrows.clear();
        score = 0;
        shots = 0;
        isPaused = false;
    }
}
