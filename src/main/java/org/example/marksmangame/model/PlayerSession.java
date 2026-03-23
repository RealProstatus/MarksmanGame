package org.example.marksmangame.model;

public class PlayerSession {
    private final String id;
    private final String name;
    private final int colorIndex;
    private boolean ready;
    private boolean connected = true;
    private int score;
    private int shots;

    public PlayerSession(String id, String name, int colorIndex) {
        this.id = id;
        this.name = name;
        this.colorIndex = colorIndex;
    }

    public void resetStats() {
        score = 0;
        shots = 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getColorIndex() {
        return colorIndex;
    }

    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        score += points;
    }

    public int getShots() {
        return shots;
    }

    public void incrementShots() {
        shots++;
    }
}
