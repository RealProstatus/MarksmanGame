package org.example.marksmangame.server;

import org.example.marksmangame.model.GameModel;
import org.example.marksmangame.model.PlayerSession;
import org.example.marksmangame.net.protocol.Req;
import org.example.marksmangame.net.protocol.Resp;
import org.example.marksmangame.net.protocol.TypeMsg;
import org.example.marksmangame.observer.IEvent;
import org.example.marksmangame.threads.GameLogicThread;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameServer {
    public static final int PORT = 3124;

    private final GameModel model = BServerModel.getModel();
    private final Object lifecycleLock = new Object();
    private GameLogicThread logicThread;

    // Server thread sits on accept(); each new socket gets its own wrapper and reader thread
    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Game server started on port " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                new ServerClientConnection(this, socket);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not start the game server", e);
        }
    }

    // Tiny dispatcher: decode the command type and send it to the right handler
    public void handleRequest(ServerClientConnection connection, Req request) {
        if (request == null || request.getType() == null) {
            return;
        }

        switch (request.getType()) {
            case CONNECT -> handleConnect(connection, request.getPlayerName());
            case READY -> handleReady(connection);
            case PAUSE -> handlePause(connection);
            case SHOT -> handleShot(connection, request.getShotY());
            case DISCONNECT -> disconnectClient(connection);
            case LEADERBOARD_REQUEST -> handleLeaderboardRequest(connection);
            case CONNECT_SPECTATOR -> handleConnectSpectator(connection);
            case LEADERBOARD_SPECTATOR_REQUEST -> handleLeaderboardSpectator(connection);
        }
    }

    private void handleLeaderboardSpectator(ServerClientConnection connection) {
        // Отправляем таблицу без постановки игры на паузу
        Resp resp = new Resp();
        resp.setLeaderboard(model.getPlayerDao().getLeaderboard());
        connection.sendResp(resp);
    }

    private void handleConnectSpectator(ServerClientConnection connection) {
        synchronized (lifecycleLock) {
            // Подписываем зрителя, но не добавляем как игрока
            IEvent observer = () -> connection.sendResp(Resp.accepted(model.getSnapshot()));
            connection.setObserver(observer);
            model.addObserver(observer);
            connection.sendResp(Resp.accepted(model.getSnapshot()));
        }
    }

    public void handleConnectionClosed(ServerClientConnection connection) {
        disconnectClient(connection);
    }

    // Connect validates the name, creates a player, and wires a push callback for snapshots
    private void handleConnect(ServerClientConnection connection, String rawPlayerName) {
        if (connection.getPlayerId() != null) {
            connection.sendResp(Resp.rejected("Player is already connected"));
            return;
        }

        String playerName = rawPlayerName == null ? "" : rawPlayerName.trim();
        if (playerName.isEmpty()) {
            connection.sendResp(Resp.rejected("Enter a player name"));
            connection.close();
            return;
        }

        PlayerSession player;
        IEvent observer;

        synchronized (lifecycleLock) {
            if (model.isFull()) {
                connection.sendResp(Resp.rejected("Server is full"));
                connection.close();
                return;
            }

            if (model.hasPlayerName(playerName)) {
                connection.sendResp(Resp.rejected("A player with that name is already connected"));
                connection.close();
                return;
            }

            player = model.addPlayer(playerName);
            connection.setPlayerId(player.getId());

            // Each client gets its own observer that pushes the latest full snapshot down the socket
            observer = () -> connection.sendResp(Resp.accepted(model.getSnapshot()));
            connection.setObserver(observer);
            model.addObserver(observer);
        }

        model.event();
    }

    // Ready either starts a new round or resumes a paused one once everybody is ready
    private void handleReady(ServerClientConnection connection) {
        if (connection.getPlayerId() == null) {
            return;
        }

        synchronized (lifecycleLock) {
            model.markPlayerReady(connection.getPlayerId());

            switch (model.getPhase()) {
                case LOBBY, FINISHED -> {
                    if (model.areAllPlayersReady()) {
                        model.startNewRound();
                        restartLogicThread();
                    }
                }
                case PAUSED -> {
                    if (model.areAllPlayersReady()) {
                        model.resumeRound();
                        restartLogicThread();
                    }
                }
                default -> {
                }
            }
        }

        model.event();
    }

    // Pause freezes the loop first, then the paused snapshot goes out to everyone
    private void handlePause(ServerClientConnection connection) {
        if (connection.getPlayerId() == null) {
            return;
        }

        boolean paused;
        synchronized (lifecycleLock) {
            paused = model.requestPause(connection.getPlayerId());
            if (paused) {
                stopLogicThread();
            }
        }

        if (paused) {
            model.event();
        }
    }

    // Shots are just commands; the actual arrow is created inside the server model
    private void handleShot(ServerClientConnection connection, Double shotY) {
        if (connection.getPlayerId() == null || shotY == null) {
            return;
        }

        boolean added = model.addArrowForPlayer(connection.getPlayerId(), shotY);
        if (added) {
            model.event();
        }
    }

    // Disconnect tears down observer wiring, model state, and the socket in one place
    private void disconnectClient(ServerClientConnection connection) {
        synchronized (lifecycleLock) {
            if (connection.isClosed() && connection.getPlayerId() == null) {
                return;
            }

            if (connection.getObserver() != null) {
                model.removeObserver(connection.getObserver());
                connection.setObserver(null);
            }

            if (connection.getPlayerId() != null) {
                if (model.getPhase() != org.example.marksmangame.net.protocol.GamePhase.LOBBY) {
                    stopLogicThread();
                }
                model.removePlayer(connection.getPlayerId());
                connection.setPlayerId(null);
            }

            connection.close();
        }

        model.event();
    }

    private void handleLeaderboardRequest(ServerClientConnection connection) {
        if (connection.getPlayerId() == null) return;

        synchronized (lifecycleLock) {
            boolean paused = model.requestPause(connection.getPlayerId());
            if (paused) stopLogicThread();
        }
        model.event(); // broadcast PAUSED status

        // send the leaderboard to the requesting client
        Resp resp = new Resp();
        resp.setLeaderboard(model.getPlayerDao().getLeaderboard());
        connection.sendResp(resp);
    }

    // Round start and resume both boil down to: stop old loop, start a fresh one
    private void restartLogicThread() {
        stopLogicThread();
        logicThread = new GameLogicThread(model);
        logicThread.start();
    }

    // interrupt + join keeps us from accidentally running two loops at once
    private void stopLogicThread() {
        GameLogicThread thread = logicThread;
        logicThread = null;

        if (thread == null) {
            return;
        }

        thread.interrupt();
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
