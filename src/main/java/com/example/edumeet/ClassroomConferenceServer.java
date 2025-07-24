package com.example.edumeet;

import com.example.edumeet.conference.ClientHandler;
import com.example.edumeet.conference.StreamRouter;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;

public class ClassroomConferenceServer {
    private int VIDEOPORT = 55555;
    private int AUDIOPORT = 55556;
    private int SCREENPORT = 55557;
    private static boolean isServerOn = false;
    List<Thread> localThreads = new ArrayList<>();
    StreamRouter streamRouter = new StreamRouter();

    
    private int portsAssigned = 0;

    public int getPortsAssigned() {
        return portsAssigned;
    }

    public static String getTeacherIp() {
        // This should return the actual IP address of the teacher
        // For now, we return a placeholder IP address
        try {
            java.net.InetAddress localHost = java.net.InetAddress.getLocalHost();
            return localHost.getHostAddress();
        } catch (IOException e) {
            e.printStackTrace();
            return "127.0.0.1";
        }
    }

    public int getVideoPort() {
        return VIDEOPORT;
    }   
    public int getAudioPort() {
        return AUDIOPORT;
    }   
    public int getScreenPort() {
        return SCREENPORT;
    }

    public static boolean isServerOn() {
        return isServerOn;
    }

    private ServerSocket findPort(){
        try {
            ServerSocket serverSocket = new ServerSocket(0);
            System.out.println("Server started on port " + serverSocket.getLocalPort());
            return serverSocket;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    private void videoStream(){
        try (ServerSocket serverSocket = findPort()) {
            if (serverSocket == null) {
                System.err.println("Failed to start video server.");
                return;
            }
            VIDEOPORT = serverSocket.getLocalPort();

            System.out.println("Server started on port " + VIDEOPORT);
            portsAssigned++;

            while (!Thread.currentThread().isInterrupted()) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected video: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket,"VIDEO", streamRouter);
                Thread videoHandler = new Thread(handler);
                videoHandler.setDaemon(true);
                App.allThreads.get("VIDEO").add(videoHandler);
                localThreads.add(videoHandler);
                videoHandler.start();
                
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void audioStream(){
        try (ServerSocket serverSocket = findPort()) {
            if (serverSocket == null) {
                System.err.println("Failed to start audio server.");
                return;
            }
            AUDIOPORT = serverSocket.getLocalPort();

            System.out.println("Audio server started on port " + AUDIOPORT);

            portsAssigned++;

            while (!Thread.currentThread().isInterrupted()) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Audio client connected: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket,"AUDIO", streamRouter);

                Thread audioHandler = new Thread(handler);
                localThreads.add(audioHandler);

                audioHandler.setDaemon(true);
                App.allThreads.get("AUDIO").add(audioHandler);
                audioHandler.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void screenStream(){
        try (ServerSocket serverSocket = findPort()) {
            if (serverSocket == null) {
                System.err.println("Failed to start screen server.");
                return;
            }
            SCREENPORT = serverSocket.getLocalPort();
            System.out.println("Screen server started on port " + SCREENPORT);
            portsAssigned++;

            while (!Thread.currentThread().isInterrupted()) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Screen client connected: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket,"SCREEN", streamRouter);
                
                Thread screenHandler = new Thread(handler);
                screenHandler.setDaemon(true);
                App.allThreads.get("SCREEN").add(screenHandler);
                localThreads.add(screenHandler);
                screenHandler.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public ClassroomConferenceServer() {
        isServerOn = true;
        // Constructor can be used to initialize any resources if needed
        System.out.println("Starting Classroom Conference Server...");
        if(!App.allThreads.containsKey("VIDEO")) {
            App.allThreads.put("VIDEO", new ArrayList<>());
        }
        Thread videoThread = new Thread(this::videoStream);
        localThreads.add(videoThread);

        videoThread.setDaemon(true);
        App.allThreads.get("VIDEO").add(videoThread);
        videoThread.start();

        if(!App.allThreads.containsKey("AUDIO")) {
            App.allThreads.put("AUDIO", new ArrayList<>());
        }
        Thread audioThread = new Thread(this::audioStream);
        audioThread.setDaemon(true);
        App.allThreads.get("AUDIO").add(audioThread);
        localThreads.add(audioThread);
        audioThread.start();

        if(!App.allThreads.containsKey("SCREEN")) {
            App.allThreads.put("SCREEN", new ArrayList<>());
        }
        Thread screenThread = new Thread(this::screenStream);
        
        screenThread.setDaemon(true);
        App.allThreads.get("SCREEN").add(screenThread);
        localThreads.add(screenThread);
        screenThread.start();
    }


    public void closeThreads(){
        System.out.println("Closing Classroom Conference Server threads...");
        for (Thread thread : localThreads) {
            
            if (thread.isAlive()) {
                thread.interrupt();
            }
            if(App.allThreads.containsKey("VIDEO")) {
                App.allThreads.get("VIDEO").remove(thread);
            }
            if(App.allThreads.containsKey("AUDIO")) {
                App.allThreads.get("AUDIO").remove(thread);
            }
            if(App.allThreads.containsKey("SCREEN")) {
                App.allThreads.get("SCREEN").remove(thread);
            }
        }

        isServerOn = false;

        localThreads.clear();

        System.out.println("Classroom Conference Server threads closed.");
        
    }

    public static void main(String[] args) {
        // if(isServerOn) {
        //     System.out.println("Server is already running.");
        //     return;
        // }
        // isServerOn = true;


        // System.out.println("Starting Classroom Conference Server...");
        // if(!App.allThreads.containsKey("VIDEO")) {
        //     App.allThreads.put("VIDEO", new ArrayList<>());
        // }
        // Thread videoThread = new Thread(ClassroomConferenceServer::videoStream);

        // videoThread.setDaemon(true);
        // App.allThreads.get("VIDEO").add(videoThread);
        // videoThread.start();

        // if(!App.allThreads.containsKey("AUDIO")) {
        //     App.allThreads.put("AUDIO", new ArrayList<>());
        // }
        // Thread audioThread = new Thread(ClassroomConferenceServer::audioStream);
        // audioThread.setDaemon(true);
        // App.allThreads.get("AUDIO").add(audioThread);
        // audioThread.start();

        // if(!App.allThreads.containsKey("SCREEN")) {
        //     App.allThreads.put("SCREEN", new ArrayList<>());
        // }
        // Thread screenThread = new Thread(ClassroomConferenceServer::screenStream);

        // screenThread.setDaemon(true);
        // App.allThreads.get("SCREEN").add(screenThread);
        // screenThread.start();
        
        
        // new Thread(() -> {
        //     videoStream();
        // }).start();
        // new Thread(() -> {
        //     audioStream();
        // }).start();
        // new Thread(() -> {
        //     screenStream();
        // }).start();


    }
}
