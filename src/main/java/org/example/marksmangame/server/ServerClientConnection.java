package org.example.marksmangame.server;

import com.google.gson.Gson;
import org.example.marksmangame.net.protocol.Req;
import org.example.marksmangame.net.protocol.Resp;
import org.example.marksmangame.observer.IEvent;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;

public class ServerClientConnection {
    private final GameServer server;
    private final Socket socket;
    private final Gson gson = new Gson();
    private final DataOutputStream outputStream;
    private final DataInputStream inputStream;
    private final Thread readThread;
    private volatile boolean closed;
    private String playerId;
    private IEvent observer;

    // Every connected client gets its own server-side socket wrapper and reader thread
    public ServerClientConnection(GameServer server, Socket socket) throws IOException {
        this.server = server;
        this.socket = socket;
        this.outputStream = new DataOutputStream(socket.getOutputStream());
        this.inputStream = new DataInputStream(socket.getInputStream());
        this.readThread = new Thread(this::readLoop, "marksman-server-client-" + socket.getPort());
        this.readThread.setDaemon(true);
        this.readThread.start();
    }

    // Server replies are full snapshots wrapped into a response envelope
    public synchronized void sendResp(Resp response) {
        if (closed) {
            return;
        }

        try {
            outputStream.writeUTF(gson.toJson(response));
            outputStream.flush();
        } catch (IOException e) {
            close();
            server.handleConnectionClosed(this);
        }
    }

    public synchronized void close() {
        if (closed) {
            return;
        }

        closed = true;
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public boolean isClosed() {
        return closed;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public IEvent getObserver() {
        return observer;
    }

    public void setObserver(IEvent observer) {
        this.observer = observer;
    }

    // Reader thread blocks on the socket and forwards parsed requests to the server orchestrator
    private void readLoop() {
        try {
            while (!closed) {
                Req request = gson.fromJson(inputStream.readUTF(), Req.class);
                server.handleRequest(this, request);
            }
        } catch (SocketException ignored) {
            if (!closed) {
                server.handleConnectionClosed(this);
            }
        } catch (IOException e) {
            if (!closed) {
                server.handleConnectionClosed(this);
            }
        } finally {
            close();
        }
    }
}
