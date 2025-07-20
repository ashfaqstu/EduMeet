package com.example.edumeet.conference;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StreamRouter {
    private static final Map<String, DataOutputStream> clients = new ConcurrentHashMap<>();

    public static void registerClient(String clientId, DataOutputStream out) {
        clients.put(clientId, out);
        System.out.println("Registered client: " + clientId);
    }

    public static void removeClient(String clientId) {
        clients.remove(clientId);
        System.out.println("Removed client: " + clientId);
    }

    public static void broadcast(String type, String senderId, byte[] data) {
        for (Map.Entry<String, DataOutputStream> entry : clients.entrySet()) {
            String clientId = entry.getKey();
            DataOutputStream out = entry.getValue();
            //System.out.println("in stream router broadcast");

            if (!clientId.equals(senderId)|| type.equals("VIDEO") || type.equals("SCREEN")) {
//            if (!clientId.equals(senderId)) {
                try {
                    out.writeUTF(type);
                    out.writeInt(data.length);
                    out.write(data);
                    out.flush();
                } catch (IOException e) {
                    System.out.println("Failed to send to client: " + clientId);
                    // Optionally remove dead clients
                }
            }
        }
    }
}