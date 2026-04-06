package org.example.marksmangame.net.protocol;

import org.example.marksmangame.model.GameBounds;

import java.util.ArrayList;
import java.util.List;

public class GameSnapshot {
    private GamePhase phase = GamePhase.LOBBY;
    private List<PlayerState> players = new ArrayList<>();
    private List<TargetState> targets = new ArrayList<>();
    private List<ArrowState> arrows = new ArrayList<>();
    private String winnerName;
    private String statusMessage;
    private double fieldWidth = GameBounds.DEFAULT_WIDTH;
    private double fieldHeight = GameBounds.DEFAULT_HEIGHT;

    public GameSnapshot() {
    }

    public GameSnapshot(
            GamePhase phase,
            List<PlayerState> players,
            List<TargetState> targets,
            List<ArrowState> arrows,
            String winnerName,
            String statusMessage,
            double fieldWidth,
            double fieldHeight
    ) {
        this.phase = phase;
        this.players = players;
        this.targets = targets;
        this.arrows = arrows;
        this.winnerName = winnerName;
        this.statusMessage = statusMessage;
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
    }

    // Used to create lobby
    public static GameSnapshot empty(String statusMessage) {
        return new GameSnapshot(
                GamePhase.LOBBY,
                List.of(),
                List.of(),
                List.of(),
                null,
                statusMessage,
                GameBounds.DEFAULT_WIDTH,
                GameBounds.DEFAULT_HEIGHT
        );
    }

    public GamePhase getPhase() {
        return phase;
    }

    public List<PlayerState> getPlayers() {
        return players;
    }

    public List<TargetState> getTargets() {
        return targets;
    }

    public List<ArrowState> getArrows() {
        return arrows;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public double getFieldWidth() {
        return fieldWidth;
    }

    public double getFieldHeight() {
        return fieldHeight;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public void setPlayers(List<PlayerState> players) {
        this.players = players == null ? new ArrayList<>() : players;
    }

    public void setTargets(List<TargetState> targets) {
        this.targets = targets == null ? new ArrayList<>() : targets;
    }

    public void setArrows(List<ArrowState> arrows) {
        this.arrows = arrows == null ? new ArrayList<>() : arrows;
    }

    public void setWinnerName(String winnerName) {
        this.winnerName = winnerName;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public void setFieldWidth(double fieldWidth) {
        this.fieldWidth = fieldWidth;
    }

    public void setFieldHeight(double fieldHeight) {
        this.fieldHeight = fieldHeight;
    }
}
