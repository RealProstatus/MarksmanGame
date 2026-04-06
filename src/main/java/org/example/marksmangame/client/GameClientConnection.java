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

    // One dedicated reader thread keeps the socket draining while the FX thread stays free
    public GameClientConnection(String host, int port, ClientGameModel model) throws IOException {
        this.model = model;
        this.socket = new Socket(host, port);
        this.outputStream = new DataOutputStream(socket.getOutputStream());
        this.inputStream = new DataInputStream(socket.getInputStream());
        this.readThread = new Thread(this::readLoop, "marksman-client-reader");
        this.readThread.setDaemon(true);
        this.readThread.start();
    }

    // All outbound client commands end up here as JSON over the same TCP socket
    public synchronized void sendReq(Req request) {
        if (closed) {
            return;
        }

        try {
            outputStream.writeUTF(gson.toJson(request));
            outputStream.flush();
        } catch (IOException e) {
            close();
            model.handleConnectionClosed("Connection to the server was lost");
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

    // Reader thread just keeps pulling full responses and handing them to the client model
    private void readLoop() {
        try {
            while (!closed) {
                Resp response = gson.fromJson(inputStream.readUTF(), Resp.class);
                model.applyResponse(response);
            }
        } catch (SocketException ignored) {
            if (!closed) {
                model.handleConnectionClosed("Connection to the server was lost");
            }
        } catch (IOException e) {
            if (!closed) {
                model.handleConnectionClosed("Connection to the server was lost");
            }
        } finally {
            close();
        }
    }
}
