package org.example.marksmangame.client;

import com.google.gson.Gson;
import org.example.marksmangame.net.protocol.Req;
import org.example.marksmangame.net.protocol.Resp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;

public class GameClientConnection {
    private final ClientGameModel model;
    private final Socket socket;
    private final Gson gson = new Gson();
    private final DataOutputStream outputStream;
    private final DataInputStream inputStream;
    private final Thread readThread;
    private volatile boolean closed;

    public GameClientConnection(String host, int port, ClientGameModel model) throws IOException {
        this.model = model;
        this.socket = new Socket(host, port);
        this.outputStream = new DataOutputStream(socket.getOutputStream());
        this.inputStream = new DataInputStream(socket.getInputStream());
        this.readThread = new Thread(this::readLoop, "marksman-client-reader");
        this.readThread.setDaemon(true);
        this.readThread.start();
    }

    public synchronized void sendReq(Req request) {
        if (closed) {
            return;
        }

        try {
            outputStream.writeUTF(gson.toJson(request));
            outputStream.flush();
        } catch (IOException e) {
            close();
            model.handleConnectionClosed("\u0421\u043e\u0435\u0434\u0438\u043d\u0435\u043d\u0438\u0435 \u0441 \u0441\u0435\u0440\u0432\u0435\u0440\u043e\u043c \u043f\u043e\u0442\u0435\u0440\u044f\u043d\u043e.");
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

    private void readLoop() {
        try {
            while (!closed) {
                Resp response = gson.fromJson(inputStream.readUTF(), Resp.class);
                model.applyResponse(response);
            }
        } catch (SocketException ignored) {
            if (!closed) {
                model.handleConnectionClosed("\u0421\u043e\u0435\u0434\u0438\u043d\u0435\u043d\u0438\u0435 \u0441 \u0441\u0435\u0440\u0432\u0435\u0440\u043e\u043c \u043f\u043e\u0442\u0435\u0440\u044f\u043d\u043e.");
            }
        } catch (IOException e) {
            if (!closed) {
                model.handleConnectionClosed("\u0421\u043e\u0435\u0434\u0438\u043d\u0435\u043d\u0438\u0435 \u0441 \u0441\u0435\u0440\u0432\u0435\u0440\u043e\u043c \u043f\u043e\u0442\u0435\u0440\u044f\u043d\u043e.");
            }
        } finally {
            close();
        }
    }
}
