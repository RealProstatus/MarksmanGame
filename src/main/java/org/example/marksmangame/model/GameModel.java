package org.example.marksmangame.model;

import org.example.marksmangame.factory.TargetFactory;
import org.example.marksmangame.model.db.PlayerDao;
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
    private final PlayerDao playerDao = new PlayerDao();

    private GamePhase phase = GamePhase.LOBBY;
    private String winnerName;
    private String statusMessage = "Waiting for players to connect";
    private long playerSequence = 1;
    private long arrowSequence = 1;

    public synchronized void addObserver(IEvent observer) {
        observers.add(observer);
    }

    public synchronized void removeObserver(IEvent observer) {
        observers.remove(observer);
    }

    // Push a fresh snapshot to every subscriber: clients, panels, whoever is listening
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

    // Server owns player creation so ids, names, and colors stay consistent for everyone
    public synchronized PlayerSession addPlayer(String playerName) {
        playerDao.getOrCreatePlayer(playerName); // if new, create account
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
            statusMessage = "Waiting for players to connect";
            return;
        }

        if (phase != GamePhase.LOBBY) {
            abortCurrentRound("A player disconnected - waiting for everyone to get ready again");
        } else {
            updateWaitingStatus();
        }
    }

    // Ready flags only matter while we are not simulating a live round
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

    // New round means clean scores, fresh targets, and no leftover arrows
    public synchronized void startNewRound() {
        resetAllStats();
        arrows.clear();
        targets.clear();
        initializeTargets();
        winnerName = null;
        phase = GamePhase.RUNNING;
        statusMessage = "Match started";
    }

    // Resume keeps the world as-is; it only restarts ticking
    public synchronized void resumeRound() {
        phase = GamePhase.RUNNING;
        statusMessage = "Match resumed";
    }

    // Pause is cooperative: one player asks, server freezes the world for everyone
    public synchronized boolean requestPause(String playerId) {
        PlayerSession player = players.get(playerId);
        if (player == null) return false;

        if (phase == GamePhase.RUNNING) {
            phase = GamePhase.PAUSED;
            player.setReady(false);
            updateWaitingStatus();
            return true;
        } else if (phase == GamePhase.PAUSED) {
            player.setReady(false); // remove the readiness from the one who also opened the table
            updateWaitingStatus();
        }
        return false;
    }

    // Every shot is created on the server so clients cannot invent local game state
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

    // This is the main server tick: move everything, resolve hits, drop dead arrows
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
            statusMessage = "Match in progress";
            return true;
        }

        return false;
    }

    public synchronized GamePhase getPhase() {
        return phase;
    }

    // Snapshots are the only thing clients ever see, so flatten the whole world here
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

    // We score on the arrow tip only, and the first player to 6 ends the round on the spot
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

    // End-of-round state sticks around so clients can show the winner and queue the next match
    private void finishRound(PlayerSession winner) {
        playerDao.addWin(winner.getName());
        phase = GamePhase.FINISHED;
        winnerName = winner.getName();
        resetReadyFlags();
        statusMessage = "Winner: " + winnerName + " Press Ready to start a new match";
    }

    // If somebody drops mid-game, the safest move is to reset back to the lobby
    private void abortCurrentRound(String message) {
        arrows.clear();
        targets.clear();
        winnerName = null;
        phase = GamePhase.LOBBY;
        resetReadyFlags();
        resetAllStats();
        statusMessage = message;
    }

    // Target creation is centralized so the lab rules stay in one place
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

    // Build a plain-English status line from the current phase and ready count
    private void updateWaitingStatus() {
        if (players.isEmpty()) {
            statusMessage = "Waiting for players to connect";
            return;
        }

        int readyCount = 0;
        for (PlayerSession player : players.values()) {
            if (player.isReady()) {
                readyCount++;
            }
        }

        String progress = "Ready: " + readyCount + " / " + players.size() + " players";

        if (phase == GamePhase.PAUSED) {
            statusMessage = "Paused - " + progress + " Everyone needs to press Ready to continue";
        } else if (phase == GamePhase.FINISHED && winnerName != null) {
            statusMessage = "Winner: " + winnerName + " " + progress + " Press Ready to start a new match";
        } else {
            statusMessage = progress + " Waiting to start";
        }
    }

    public PlayerDao getPlayerDao() {
        return playerDao;
    }
}
