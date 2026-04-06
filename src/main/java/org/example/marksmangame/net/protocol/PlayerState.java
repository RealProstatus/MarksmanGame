package org.example.marksmangame.net.protocol;

public class PlayerState {
    private String id;
    private String name;
    private int score;
    private int shots;
    private boolean ready;
    private boolean connected;
    private int colorIndex;

    public PlayerState() {
    }

    public PlayerState(String id, String name, int score, int shots, boolean ready, boolean connected, int colorIndex) {
        this.id = id;
        this.name = name;
        this.score = score;
        this.shots = shots;
        this.ready = ready;
        this.connected = connected;
        this.colorIndex = colorIndex;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public int getShots() {
        return shots;
    }

    public boolean isReady() {
        return ready;
    }

    public int getColorIndex() {
        return colorIndex;
    }

    public void setColorIndex(int colorIndex) {
        this.colorIndex = colorIndex;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    public boolean isConnected() {
        return connected;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public void setShots(int shots) {
        this.shots = shots;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setName(String name) {
        this.name = name;
    }
}
