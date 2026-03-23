package org.example.marksmangame.model;

import org.example.marksmangame.factory.TargetFactory;
import org.example.marksmangame.net.protocol.ArrowState;
import org.example.marksmangame.net.protocol.GamePhase;
import org.example.marksmangame.net.protocol.GameSnapshot;
import org.example.marksmangame.net.protocol.PlayerState;
import org.example.marksmangame.net.protocol.TargetState;
import org.example.marksmangame.observer.IEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GameModel {
    public static final int MAX_PLAYERS = 4;
    public static final int WIN_SCORE = 6;
    public static final double SHOOTING_ZONE_WIDTH = 60.0;
    public static final double ARROW_SPEED = 12.0;

    private final List<IEvent> observers = new ArrayList<>();
    private final Map<String, PlayerSession> players = new LinkedHashMap<>();
    private final List<Target> targets = new ArrayList<>();
    private final List<Arrow> arrows = new ArrayList<>();
    private final GameBounds fieldBounds = GameBounds.of(GameBounds.DEFAULT_WIDTH, GameBounds.DEFAULT_HEIGHT);

    private GamePhase phase = GamePhase.LOBBY;
    private String winnerName;
    private String statusMessage = "\u041e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u044f \u0438\u0433\u0440\u043e\u043a\u043e\u0432.";
    private long playerSequence = 1;
    private long arrowSequence = 1;

    public synchronized void addObserver(IEvent observer) {
        observers.add(observer);
    }

    public synchronized void removeObserver(IEvent observer) {
        observers.remove(observer);
    }

    public void event() {
        List<IEvent> snapshotObservers;
        synchronized (this) {
            snapshotObservers = List.copyOf(observers);
        }

        for (IEvent observer : snapshotObservers) {
            observer.event();
        }
    }

    public synchronized boolean isFull() {
        return players.size() >= MAX_PLAYERS;
    }

    public synchronized boolean hasPlayerName(String playerName) {
        for (PlayerSession player : players.values()) {
            if (player.getName().equalsIgnoreCase(playerName)) {
                return true;
            }
        }
        return false;
    }

    public synchronized PlayerSession addPlayer(String playerName) {
        PlayerSession player = new PlayerSession("player-" + playerSequence++, playerName, nextColorIndex());
        players.put(player.getId(), player);
        updateWaitingStatus();
        return player;
    }

    public synchronized void removePlayer(String playerId) {
        players.remove(playerId);

        if (players.isEmpty()) {
            arrows.clear();
            targets.clear();
            winnerName = null;
            phase = GamePhase.LOBBY;
            statusMessage = "\u041e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u044f \u0438\u0433\u0440\u043e\u043a\u043e\u0432.";
            return;
        }

        if (phase != GamePhase.LOBBY) {
            abortCurrentRound("\u0418\u0433\u0440\u043e\u043a \u043e\u0442\u043a\u043b\u044e\u0447\u0438\u043b\u0441\u044f. \u041e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u043d\u043e\u0432\u043e\u0439 \u0433\u043e\u0442\u043e\u0432\u043d\u043e\u0441\u0442\u0438.");
        } else {
            updateWaitingStatus();
        }
    }

    public synchronized void markPlayerReady(String playerId) {
        PlayerSession player = players.get(playerId);
        if (player == null || phase == GamePhase.RUNNING) {
            return;
        }

        player.setReady(true);
        updateWaitingStatus();
    }

    public synchronized boolean areAllPlayersReady() {
        return !players.isEmpty() && players.values().stream().allMatch(PlayerSession::isReady);
    }

    public synchronized void startNewRound() {
        resetAllStats();
        arrows.clear();
        targets.clear();
        initializeTargets();
        winnerName = null;
        phase = GamePhase.RUNNING;
        statusMessage = "\u0418\u0433\u0440\u0430 \u043d\u0430\u0447\u0430\u043b\u0430\u0441\u044c.";
    }

    public synchronized void resumeRound() {
        phase = GamePhase.RUNNING;
        statusMessage = "\u0418\u0433\u0440\u0430 \u043f\u0440\u043e\u0434\u043e\u043b\u0436\u0435\u043d\u0430.";
    }

    public synchronized boolean requestPause(String playerId) {
        if (phase != GamePhase.RUNNING) {
            return false;
        }

        PlayerSession player = players.get(playerId);
        if (player == null) {
            return false;
        }

        phase = GamePhase.PAUSED;
        player.setReady(false);
        updateWaitingStatus();
        return true;
    }

    public synchronized boolean addArrowForPlayer(String playerId, double shotY) {
        if (phase != GamePhase.RUNNING) {
            return false;
        }

        PlayerSession player = players.get(playerId);
        if (player == null) {
            return false;
        }

        double safeY = Math.max(0.0, Math.min(shotY, fieldBounds.height()));
        player.incrementShots();
        arrows.add(new Arrow("arrow-" + arrowSequence++, playerId, SHOOTING_ZONE_WIDTH, safeY, ARROW_SPEED));
        return true;
    }

    public synchronized boolean advanceFrame() {
        if (phase != GamePhase.RUNNING) {
            return false;
        }

        for (Target target : targets) {
            target.update(fieldBounds);
        }
        for (Arrow arrow : arrows) {
            arrow.update(fieldBounds);
        }

        checkCollisions();
        arrows.removeIf(arrow -> !arrow.isActive());

        if (phase == GamePhase.RUNNING) {
            statusMessage = "\u0418\u0433\u0440\u0430 \u0438\u0434\u0435\u0442.";
            return true;
        }

        return false;
    }

    public synchronized GamePhase getPhase() {
        return phase;
    }

    public synchronized GameSnapshot getSnapshot() {
        List<PlayerState> playerStates = new ArrayList<>();
        for (PlayerSession player : players.values()) {
            playerStates.add(new PlayerState(
                    player.getId(),
                    player.getName(),
                    player.getScore(),
                    player.getShots(),
                    player.isReady(),
                    player.isConnected(),
                    player.getColorIndex()
            ));
        }

        List<TargetState> targetStates = new ArrayList<>();
        for (Target target : targets) {
            targetStates.add(new TargetState(
                    target.getId(),
                    target.getX(),
                    target.getY(),
                    target.getRadius(),
                    target.getPoints()
            ));
        }

        List<ArrowState> arrowStates = new ArrayList<>();
        for (Arrow arrow : arrows) {
            if (arrow.isActive()) {
                arrowStates.add(new ArrowState(
                        arrow.getId(),
                        arrow.getOwnerId(),
                        arrow.getX(),
                        arrow.getY(),
                        arrow.getWidth(),
                        true
                ));
            }
        }

        return new GameSnapshot(
                phase,
                playerStates,
                targetStates,
                arrowStates,
                winnerName,
                statusMessage,
                fieldBounds.width(),
                fieldBounds.height()
        );
    }

    private void checkCollisions() {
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
                    PlayerSession owner = players.get(arrow.getOwnerId());
                    if (owner != null) {
                        owner.addScore(target.getPoints());
                        if (owner.getScore() >= WIN_SCORE) {
                            finishRound(owner);
                        }
                    }
                    arrow.setActive(false);
                    break;
                }
            }
        }
    }

    private void finishRound(PlayerSession winner) {
        phase = GamePhase.FINISHED;
        winnerName = winner.getName();
        resetReadyFlags();
        statusMessage = "\u041f\u043e\u0431\u0435\u0434\u0438\u0442\u0435\u043b\u044c: " + winnerName
                + ". \u041d\u0430\u0436\u043c\u0438\u0442\u0435 \u00ab\u0413\u043e\u0442\u043e\u0432\u00bb \u0434\u043b\u044f \u043d\u043e\u0432\u043e\u0439 \u0438\u0433\u0440\u044b.";
    }

    private void abortCurrentRound(String message) {
        arrows.clear();
        targets.clear();
        winnerName = null;
        phase = GamePhase.LOBBY;
        resetReadyFlags();
        resetAllStats();
        statusMessage = message;
    }

    private void initializeTargets() {
        targets.add(TargetFactory.createNearTarget(fieldBounds.width(), fieldBounds.height()));
        targets.add(TargetFactory.createFarTarget(fieldBounds.width(), fieldBounds.height()));
    }

    private void resetAllStats() {
        for (PlayerSession player : players.values()) {
            player.resetStats();
        }
    }

    private void resetReadyFlags() {
        for (PlayerSession player : players.values()) {
            player.setReady(false);
        }
    }

    private int nextColorIndex() {
        boolean[] usedIndexes = new boolean[MAX_PLAYERS];
        for (PlayerSession player : players.values()) {
            if (player.getColorIndex() >= 0 && player.getColorIndex() < usedIndexes.length) {
                usedIndexes[player.getColorIndex()] = true;
            }
        }

        for (int index = 0; index < usedIndexes.length; index++) {
            if (!usedIndexes[index]) {
                return index;
            }
        }

        return players.size() % MAX_PLAYERS;
    }

    private void updateWaitingStatus() {
        if (players.isEmpty()) {
            statusMessage = "\u041e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u044f \u0438\u0433\u0440\u043e\u043a\u043e\u0432.";
            return;
        }

        int readyCount = 0;
        for (PlayerSession player : players.values()) {
            if (player.isReady()) {
                readyCount++;
            }
        }

        String progress = "\u0413\u043e\u0442\u043e\u0432\u044b " + readyCount + " \u0438\u0437 " + players.size() + " \u0438\u0433\u0440\u043e\u043a\u043e\u0432.";

        if (phase == GamePhase.PAUSED) {
            statusMessage = "\u041f\u0430\u0443\u0437\u0430. " + progress
                    + " \u0414\u043b\u044f \u043f\u0440\u043e\u0434\u043e\u043b\u0436\u0435\u043d\u0438\u044f \u0432\u0441\u0435\u043c \u043d\u0443\u0436\u043d\u043e \u043d\u0430\u0436\u0430\u0442\u044c \u00ab\u0413\u043e\u0442\u043e\u0432\u00bb.";
        } else if (phase == GamePhase.FINISHED && winnerName != null) {
            statusMessage = "\u041f\u043e\u0431\u0435\u0434\u0438\u0442\u0435\u043b\u044c: " + winnerName
                    + ". " + progress
                    + " \u041d\u0430\u0436\u043c\u0438\u0442\u0435 \u00ab\u0413\u043e\u0442\u043e\u0432\u00bb \u0434\u043b\u044f \u043d\u043e\u0432\u043e\u0439 \u0438\u0433\u0440\u044b.";
        } else {
            statusMessage = progress + " \u041e\u0436\u0438\u0434\u0430\u043d\u0438\u0435 \u0441\u0442\u0430\u0440\u0442\u0430.";
        }
    }
}
