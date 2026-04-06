package org.example.marksmangame.net.protocol;

public class Resp {
    private boolean accepted;
    private String errorMessage;
    private GameSnapshot snapshot;

    public Resp() {
    }

    public Resp(boolean accepted, String errorMessage, GameSnapshot snapshot) {
        this.accepted = accepted;
        this.errorMessage = errorMessage;
        this.snapshot = snapshot;
    }

    public static Resp accepted(GameSnapshot snapshot) {
        return new Resp(true, null, snapshot);
    }

    public static Resp rejected(String errorMessage) {
        return new Resp(false, errorMessage, null);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public GameSnapshot getSnapshot() {
        return snapshot;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void setSnapshot(GameSnapshot snapshot) {
        this.snapshot = snapshot;
    }
}
