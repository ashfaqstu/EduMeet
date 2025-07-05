package com.example.edumeet;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import javafx.scene.image.WritableImage;
import javafx.scene.image.PixelWriter;

public class CameraStreamServer extends Application {

    private static final int SERVER_PORT = 8080;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Create an ImageView to display the received video stream
        ImageView imageView = new ImageView();
        StackPane root = new StackPane(imageView);
        Scene scene = new Scene(root, 640, 480);
        primaryStage.setTitle("Received Camera Stream");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Run the server in a separate thread to prevent UI blocking
        Thread serverThread = new Thread(() -> {
            try {
                startServer(imageView);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        serverThread.setDaemon(true); // Ensure the thread stops when the application closes
        serverThread.start();
    }

    private void startServer(ImageView imageView) {
        try (ServerSocket serverSocket = new ServerSocket(SERVER_PORT)) {
            System.out.println("Server is listening on port " + SERVER_PORT);

            // Accept client connections
            try (Socket socket = serverSocket.accept()) {
                System.out.println("Client connected: " + socket.getInetAddress());

                InputStream inputStream = socket.getInputStream();

                while (true) {
                    // Read the incoming image bytes from the client
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] buffer = new byte[4096];
                    int bytesRead;

                    // Read data from InputStream and write it into byteArrayOutputStream
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        byteArrayOutputStream.write(buffer, 0, bytesRead);
                    }

                    // Convert the byte data into a BufferedImage
                    byte[] imageData = byteArrayOutputStream.toByteArray();
                    BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));

                    if (image != null) {
                        // Convert the BufferedImage to JavaFX Image
                        Image fxImage = convertBufferedImageToImage(image);

                        // Update the ImageView with the received image on the JavaFX thread
                        Platform.runLater(() -> imageView.setImage(fxImage));
                    } else {
                        System.err.println("Error: Failed to convert byte data to image.");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Convert BufferedImage to JavaFX Image (WritableImage)
    private Image convertBufferedImageToImage(BufferedImage bufferedImage) {
        int width = bufferedImage.getWidth();
        int height = bufferedImage.getHeight();
        WritableImage writableImage = new WritableImage(width, height);

        // Get the PixelWriter to write the data to the WritableImage
        javafx.scene.image.PixelWriter pixelWriter = writableImage.getPixelWriter();

        // Loop over all pixels and copy the BufferedImage's data to the WritableImage
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = bufferedImage.getRGB(x, y);
                pixelWriter.setArgb(x, y, rgb); // Set the RGB value for each pixel
            }
        }

        return writableImage;
    }
}
