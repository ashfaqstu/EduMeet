package com.example.edumeet.conference;

import java.io.*;
import java.net.Socket;
import java.util.UUID;

import org.bytedeco.opencv.presets.opencv_core.Str;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final DataInputStream in;
    private final DataOutputStream out;
    private final String clientId;
    StreamRouter broadCaster;
    private String type;
    public ClientHandler(Socket socket, String type, StreamRouter router) throws IOException {
        this.socket = socket;
        this.in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        this.out = new DataOutputStream(socket.getOutputStream());
        this.clientId = UUID.randomUUID().toString();
        this.type = type;
        broadCaster = router;
        // Register this client in the router
        broadCaster.registerClient(clientId, out,type);
    }

    @Override
    public void run() {
        try {
            while (socket.isConnected()) {
                String type = in.readUTF(); // e.g., "VIDEO", "AUDIO", "SCREEN"
                int length = in.readInt();
                byte[] data = new byte[length];
                in.readFully(data);

                broadCaster.broadcast(type, clientId, data);
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + clientId);
        } finally {
            broadCaster.removeClient(clientId,type);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
