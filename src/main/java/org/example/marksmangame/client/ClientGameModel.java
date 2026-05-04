package org.example.marksmangame.client;

import org.example.marksmangame.net.protocol.*;
import org.example.marksmangame.observer.IEvent;

import java.util.ArrayList;
import java.util.List;

public class ClientGameModel {
    private final List<IEvent> observers = new ArrayList<>();

    private GameSnapshot snapshot = GameSnapshot.empty("Enter your name and connect to the server");
    private String playerName = "";
    private String localStatusMessage = "Enter your name and connect to the server";
    private boolean connected;
    private boolean connectionPending;
    private GameClientConnection connection;
    private List<LeaderboardEntry> lastLeaderboard;

    public synchronized void addObserver(IEvent observer) {
        observers.add(observer);
        event();
    }

    // Fan out the latest client-side state to the UI
    public void event() {
        List<IEvent> snapshotObservers;
        synchronized (this) {
            snapshotObservers = List.copyOf(observers);
        }

        for (IEvent observer : snapshotObservers) {
            observer.event();
        }
    }

    // Keep a local placeholder state while the handshake is still in flight
    public synchronized void beginConnection(String playerName, GameClientConnection connection) {
        this.playerName = playerName;
        this.connection = connection;
        this.connected = false;
        this.connectionPending = true;
        this.localStatusMessage = "Connecting to the server";
        this.snapshot = GameSnapshot.empty(localStatusMessage);
        event();
    }

    // Once a response lands, the server snapshot becomes the source of truth
    public synchronized void applyResponse(Resp response) {
        // if leaderboard arrives, don`t change Snapshot
        if (response.getLeaderboard() != null) {
            this.lastLeaderboard = response.getLeaderboard();
            event();
            return;
        }

        if (response.isAccepted()) {
            connected = true;
            connectionPending = false;
            if (response.getSnapshot() != null) {
                snapshot = response.getSnapshot();
                if (snapshot.getStatusMessage() != null && !snapshot.getStatusMessage().isBlank()) {
                    localStatusMessage = snapshot.getStatusMessage();
                }
            }
        } else {
            connected = false;
            connectionPending = false;
            localStatusMessage = response.getErrorMessage() == null
                    ? "Could not connect to the server"
                    : response.getErrorMessage();
            snapshot = GameSnapshot.empty(localStatusMessage);
            if (connection != null) {
                connection.close();
                connection = null;
            }
        }
        event();
    }

    // If the transport dies, wipe the local connection state and fall back to an empty snapshot
    public synchronized void handleConnectionClosed(String reason) {
        connected = false;
        connectionPending = false;
        connection = null;
        localStatusMessage = reason;
        snapshot = GameSnapshot.empty(reason);
        event();
    }

    public synchronized void setLocalStatusMessage(String localStatusMessage) {
        this.localStatusMessage = localStatusMessage;
        event();
    }

    // UI actions go through this tiny gate so we only write to a live socket
    public void sendRequest(Req request) {
        GameClientConnection activeConnection;
        synchronized (this) {
            activeConnection = connection;
        }

        if (activeConnection != null) {
            activeConnection.sendReq(request);
        }
    }

    // Local disconnect updates the UI first, then tears the socket down
    public synchronized void disconnectLocal(String reason) {
        GameClientConnection activeConnection = connection;
        connection = null;
        connected = false;
        connectionPending = false;
        localStatusMessage = reason;
        snapshot = GameSnapshot.empty(reason);
        event();

        if (activeConnection != null) {
            activeConnection.close();
        }
    }

    public synchronized GameSnapshot getSnapshot() {
        return snapshot;
    }

    public synchronized String getPlayerName() {
        return playerName;
    }

    public synchronized boolean isConnected() {
        return connected;
    }

    public synchronized boolean isConnectionPending() {
        return connectionPending;
    }

    public synchronized String getResolvedStatusMessage() {
        if (snapshot.getStatusMessage() != null && !snapshot.getStatusMessage().isBlank()) {
            return snapshot.getStatusMessage();
        }
        return localStatusMessage;
    }

    // We resolve the local player from the server roster by name
    public synchronized PlayerState getLocalPlayerState() {
        for (PlayerState player : snapshot.getPlayers()) {
            if (player.getName().equals(playerName)) {
                return player;
            }
        }
        return null;
    }

    // Client is allowed to shoot only while the server says the match is live
    public synchronized boolean canShoot() {
        return connected && snapshot.getPhase() == GamePhase.RUNNING;
    }

    // Method for GameController: take and clear
    public synchronized List<LeaderboardEntry> consumeLeaderboard() {
        List<LeaderboardEntry> lb = lastLeaderboard;
        lastLeaderboard = null;
        return lb;
    }
}
