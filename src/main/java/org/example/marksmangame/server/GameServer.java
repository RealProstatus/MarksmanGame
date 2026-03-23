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

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("\u0421\u0435\u0440\u0432\u0435\u0440 \u0438\u0433\u0440\u044b \u0437\u0430\u043f\u0443\u0449\u0435\u043d \u043d\u0430 \u043f\u043e\u0440\u0442\u0443 " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                new ServerClientConnection(this, socket);
            }
        } catch (IOException e) {
            throw new RuntimeException("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0437\u0430\u043f\u0443\u0441\u0442\u0438\u0442\u044c \u0441\u0435\u0440\u0432\u0435\u0440 \u0438\u0433\u0440\u044b", e);
        }
    }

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
        }
    }

    public void handleConnectionClosed(ServerClientConnection connection) {
        disconnectClient(connection);
    }

    private void handleConnect(ServerClientConnection connection, String rawPlayerName) {
        if (connection.getPlayerId() != null) {
            connection.sendResp(Resp.rejected("\u0418\u0433\u0440\u043e\u043a \u0443\u0436\u0435 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d."));
            return;
        }

        String playerName = rawPlayerName == null ? "" : rawPlayerName.trim();
        if (playerName.isEmpty()) {
            connection.sendResp(Resp.rejected("\u0412\u0432\u0435\u0434\u0438\u0442\u0435 \u0438\u043c\u044f \u0438\u0433\u0440\u043e\u043a\u0430."));
            connection.close();
            return;
        }

        PlayerSession player;
        IEvent observer;

        synchronized (lifecycleLock) {
            if (model.isFull()) {
                connection.sendResp(Resp.rejected("\u0421\u0435\u0440\u0432\u0435\u0440 \u0443\u0436\u0435 \u0437\u0430\u043f\u043e\u043b\u043d\u0435\u043d."));
                connection.close();
                return;
            }

            if (model.hasPlayerName(playerName)) {
                connection.sendResp(Resp.rejected("\u0418\u0433\u0440\u043e\u043a \u0441 \u0442\u0430\u043a\u0438\u043c \u0438\u043c\u0435\u043d\u0435\u043c \u0443\u0436\u0435 \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d."));
                connection.close();
                return;
            }

            player = model.addPlayer(playerName);
            connection.setPlayerId(player.getId());

            observer = () -> connection.sendResp(Resp.accepted(model.getSnapshot()));
            connection.setObserver(observer);
            model.addObserver(observer);
        }

        model.event();
    }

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

    private void handleShot(ServerClientConnection connection, Double shotY) {
        if (connection.getPlayerId() == null || shotY == null) {
            return;
        }

        boolean added = model.addArrowForPlayer(connection.getPlayerId(), shotY);
        if (added) {
            model.event();
        }
    }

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

    private void restartLogicThread() {
        stopLogicThread();
        logicThread = new GameLogicThread(model);
        logicThread.start();
    }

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
