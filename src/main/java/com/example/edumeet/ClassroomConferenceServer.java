package com.example.edumeet;

import com.example.edumeet.conference.ClientHandler;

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
import java.util.Iterator;

public class ClassroomConferenceServer {
    private static final int VIDEOPORT = 55555;
    private static final int AUDIOPORT = 55556;
    private static final int SCREENPORT = 55557;
    private static void videoStream(){
        try (ServerSocket serverSocket = new ServerSocket(VIDEOPORT)) {
            System.out.println("Server started on port " + VIDEOPORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected video: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket,"VIDEO");
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private static void audioStream(){
        try (ServerSocket serverSocket = new ServerSocket(AUDIOPORT)) {
            System.out.println("Audio server started on port " + AUDIOPORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Audio client connected: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket,"AUDIO");
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private static void screenStream(){
        try (ServerSocket serverSocket = new ServerSocket(SCREENPORT)) {
            System.out.println("Screen server started on port " + SCREENPORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Screen client connected: " + clientSocket.getInetAddress());

                ClientHandler handler = new ClientHandler(clientSocket,"SCREEN");
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        new Thread(() -> {
            videoStream();
        }).start();
        new Thread(() -> {
            audioStream();
        }).start();
        new Thread(() -> {
            screenStream();
        }).start();


    }
}
