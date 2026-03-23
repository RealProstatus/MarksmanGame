package org.example.marksmangame.client;

import org.example.marksmangame.net.protocol.GamePhase;
import org.example.marksmangame.net.protocol.GameSnapshot;
import org.example.marksmangame.net.protocol.PlayerState;
import org.example.marksmangame.net.protocol.Req;
import org.example.marksmangame.net.protocol.Resp;
import org.example.marksmangame.observer.IEvent;

import java.util.ArrayList;
import java.util.List;

public class ClientGameModel {
    private final List<IEvent> observers = new ArrayList<>();

    private GameSnapshot snapshot = GameSnapshot.empty("\u0412\u0432\u0435\u0434\u0438\u0442\u0435 \u0438\u043c\u044f \u0438 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0438\u0442\u0435\u0441\u044c \u043a \u0441\u0435\u0440\u0432\u0435\u0440\u0443.");
    private String playerName = "";
    private String localStatusMessage = "\u0412\u0432\u0435\u0434\u0438\u0442\u0435 \u0438\u043c\u044f \u0438 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0438\u0442\u0435\u0441\u044c \u043a \u0441\u0435\u0440\u0432\u0435\u0440\u0443.";
    private boolean connected;
    private boolean connectionPending;
    private GameClientConnection connection;

    public synchronized void addObserver(IEvent observer) {
        observers.add(observer);
        event();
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

    public synchronized void beginConnection(String playerName, GameClientConnection connection) {
        this.playerName = playerName;
        this.connection = connection;
        this.connected = false;
        this.connectionPending = true;
        this.localStatusMessage = "\u041f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u0435 \u043a \u0441\u0435\u0440\u0432\u0435\u0440\u0443...";
        this.snapshot = GameSnapshot.empty(localStatusMessage);
        event();
    }

    public synchronized void applyResponse(Resp response) {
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
                    ? "\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0438\u0442\u044c\u0441\u044f \u043a \u0441\u0435\u0440\u0432\u0435\u0440\u0443."
                    : response.getErrorMessage();
            snapshot = GameSnapshot.empty(localStatusMessage);
            if (connection != null) {
                connection.close();
                connection = null;
            }
        }
        event();
    }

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

    public void sendRequest(Req request) {
        GameClientConnection activeConnection;
        synchronized (this) {
            activeConnection = connection;
        }

        if (activeConnection != null) {
            activeConnection.sendReq(request);
        }
    }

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

    public synchronized PlayerState getLocalPlayerState() {
        for (PlayerState player : snapshot.getPlayers()) {
            if (player.getName().equals(playerName)) {
                return player;
            }
        }
        return null;
    }

    public synchronized boolean canShoot() {
        return connected && snapshot.getPhase() == GamePhase.RUNNING;
    }
}
