package com.example.edumeet.conference;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StreamRouter {
    private final Map<String, DataOutputStream> clientsAudio = new ConcurrentHashMap<>();
    private final Map<String, DataOutputStream> clientsVideo = new ConcurrentHashMap<>();
    private final Map<String, DataOutputStream> clientsScreen = new ConcurrentHashMap<>();
    // private static final Map<String, DataOutputStream> clientsAudio = new ConcurrentHashMap<>();
    // private static final Map<String, DataOutputStream> clientsVideo = new ConcurrentHashMap<>();
    // private static final Map<String, DataOutputStream> clientsScreen = new ConcurrentHashMap<>();

    public void registerClient(String clientId, DataOutputStream out, String type) {
        if(type.equals("AUDIO")) {
            clientsAudio.put(clientId, out);
        } else if(type.equals("VIDEO")) {
            clientsVideo.put(clientId, out);
        } else if(type.equals("SCREEN")) {
            clientsScreen.put(clientId, out);
        }

        System.out.println("Registered client: " + clientId + " of type " + type);
    }

    public void removeClient(String clientId, String type) {
        if(type.equals("AUDIO")) {
            clientsAudio.remove(clientId);
        } else if(type.equals("VIDEO")) {
            clientsVideo.remove(clientId);
        } else if(type.equals("SCREEN")) {
            clientsScreen.remove(clientId);
        }

        System.out.println("Removed client: " + clientId);
    }

    public  void broadcast(String type, String senderId, byte[] data) {
        Map<String, DataOutputStream> clients = null;
        if(type.equals("AUDIO")) {
            clients = clientsAudio;
        } else if(type.equals("VIDEO") || type.equals("VIDEO_STOP")) {
            clients = clientsVideo;
        } else if(type.equals("SCREEN") || type.equals("SCREEN_STOP")) {
            clients = clientsScreen;
        } else if(type.equals("SCREEN_STOP")){
           // System.out.println("Unknown type: " + type);
            return; // Unknown type, do nothing
        }
        for (Map.Entry<String, DataOutputStream> entry : clients.entrySet()) {
            String clientId = entry.getKey();
            DataOutputStream out = entry.getValue();
            //System.out.println("in stream router broadcast");


            if (!clientId.equals(senderId)|| type.equals("SCREEN")|| type.equals("VIDEO") || type.equals("VIDEO_STOP") || type.equals("SCREEN_STOP")) { // Always send audio to all clients
                // Uncomment this if you want to log the broadcast
//            if (!clientId.equals(senderId)) {
               // System.out.println(clientId + ": " + type);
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
//    private BufferedImage scaleImage(BufferedImage original) {
//        int originalWidth = original.getWidth();
//        int originalHeight = original.getHeight();
//
//        // If image is already small enough, don't scale
//        if (originalWidth <= MAX_WIDTH) {
//            return original;
//        }
//
//        // Calculate new dimensions maintaining aspect ratio
//        int newWidth = MAX_WIDTH;
//        int newHeight = (int)(originalHeight * ((double)MAX_WIDTH / originalWidth));
//
//        // Create scaled version
//        BufferedImage scaled = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
//        Graphics2D g2d = scaled.createGraphics();
//
//        // Use better quality scaling
//        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
//        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
//
//        // Draw scaled image
//        g2d.drawImage(original, 0, 0, newWidth, newHeight, null);
//        g2d.dispose();
//
//        return scaled;
//    }
//    private static int MAX_WIDTH=600;
//    private static float COMPRESSION_QUALITY=0.20f; // Adjust as needed (0.0 to 1.0)
//    private byte[] compressImage(BufferedImage image) throws IOException {
//        ByteArrayOutputStream baos = new ByteArrayOutputStream();;
//        // Get JPG writer
//        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
//        if (!writers.hasNext()) {
//            // Fallback to standard method if no writer available
//            ImageIO.write(image, "jpg", baos);
//            return baos.toByteArray();
//        }
//
//        // Use first available writer with quality control
//        ImageWriter writer = writers.next();
//        ImageWriteParam param = writer.getDefaultWriteParam();
//
//        // Enable compression quality control
//        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
//        param.setCompressionQuality(COMPRESSION_QUALITY);
//
//        // Write compressed image
//        ImageOutputStream ios = ImageIO.createImageOutputStream(baos);
//        writer.setOutput(ios);
//        writer.write(null, new IIOImage(image, null, null), param);
//
//        // Clean up
//        ios.close();
//        writer.dispose();
//
//        return baos.toByteArray();
//    }
}