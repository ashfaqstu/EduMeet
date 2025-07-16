package com.example.edumeet;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class WebcamCaptureExample {
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(8888);
        System.out.println("Waiting for client on port 8888");


        Socket clientSocket = serverSocket.accept();
        System.out.println("Client connected: " + clientSocket.getInetAddress().getHostAddress());


        ObjectOutputStream outputStream = new ObjectOutputStream(clientSocket.getOutputStream());


        WebCamRun webCamRun = new WebCamRun(outputStream);
        webCamRun.start();
    }
}

class WebCamRun extends Thread {
    private ObjectOutputStream output;

    public WebCamRun(ObjectOutputStream output) {
        this.output = output;
    }

    @Override
    public void run() {
        try {
            Webcam webcam = Webcam.getDefault();
            webcam.open();

            while (true) {
                BufferedImage image = webcam.getImage();
                if (image != null) {

                    byte[] imageBytes = bufferedImageToByteArray(image);


                    output.writeObject(imageBytes);
                    output.flush();
                    System.out.println("Sending image to client");

                }
                Thread.sleep(20);
            }
        } catch (WebcamException | IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }


    private byte[] bufferedImageToByteArray(BufferedImage image) {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            ImageIO.write(image, "PNG", byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
