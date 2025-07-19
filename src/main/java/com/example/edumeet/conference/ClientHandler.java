package com.example.edumeet.conference;

import com.example.edumeet.conference.StreamRouter;

import java.io.*;
import java.net.Socket;
import java.util.UUID;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final DataInputStream in;
    private final DataOutputStream out;
    private final String clientId;

    public ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        this.out = new DataOutputStream(socket.getOutputStream());
        this.clientId = UUID.randomUUID().toString();

        // Register this client in the router
        StreamRouter.registerClient(clientId, out);
    }

    @Override
    public void run() {
        try {
            while (socket.isConnected()) {
                String type = in.readUTF(); // e.g., "VIDEO", "AUDIO", "SCREEN"
                int length = in.readInt();
                byte[] data = new byte[length];
                in.readFully(data);

                StreamRouter.broadcast(type, clientId, data);
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + clientId);
        } finally {
            StreamRouter.removeClient(clientId);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
