package com.example.edumeet;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.OpenCVFrameGrabber;
import org.bytedeco.javacv.Java2DFrameConverter;

import java.io.OutputStream;
import java.net.Socket;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class CameraClient extends Application {

    private static final String SERVER_ADDRESS = "localhost"; // Replace with your server's IP
    private static final int SERVER_PORT = 8080; // Replace with your server's port

    private ImageView imageViewPreview; // ImageView for the video preview
    private ImageView imageViewSent; // ImageView for the image being sent

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Create an ImageView for the video preview (right side)
        imageViewPreview = new ImageView();
        imageViewPreview.setFitWidth(640);
        imageViewPreview.setFitHeight(480);

        // Create an ImageView for the most recent image sent (left side)
        imageViewSent = new ImageView();
        imageViewSent.setFitWidth(160);
        imageViewSent.setFitHeight(480);

        // Use an HBox to arrange the two ImageViews: the sent image on the left, and the video preview on the right
        HBox hBox = new HBox();
        hBox.getChildren().addAll(imageViewSent, imageViewPreview);

        // Set up the scene and stage
        StackPane root = new StackPane();
        root.getChildren().add(hBox);
        Scene scene = new Scene(root, 800, 480); // Wider window to accommodate both views
        primaryStage.setTitle("Camera Stream with Sent Images");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Start the photo capture and image sending in a separate thread
        Thread captureThread = new Thread(() -> {
            try {
                startPhotoCapture();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        captureThread.setDaemon(true); // Ensure the thread stops when the application closes
        captureThread.start();
    }

    private void startPhotoCapture() throws Exception {
        // Start video capture using JavaCV
        FrameGrabber grabber = new OpenCVFrameGrabber(0); // 0 for default camera
        grabber.start();
        Java2DFrameConverter converter = new Java2DFrameConverter();

        // Connect to the server
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             OutputStream outputStream = socket.getOutputStream()) {

            while (true) {
                long startTime = System.currentTimeMillis();

                // Grab a frame from the camera (30 frames per second)
                Frame grabbedFrame = grabber.grab();
                if (grabbedFrame != null) {
                    // Convert the OpenCV frame to BufferedImage
                    BufferedImage bufferedImage = converter.convert(grabbedFrame);

                    // Convert the BufferedImage to JavaFX Image (WritableImage)
                    Image fxImage = convertBufferedImageToImage(bufferedImage);

                    // Update the video preview ImageView on the JavaFX thread
                    Platform.runLater(() -> imageViewPreview.setImage(fxImage));

                    // Send the image to the server
                    ImageIO.write(bufferedImage, "jpg", outputStream);
                    outputStream.flush();

                    // Update the most recent image sent ImageView on the JavaFX thread
                    Platform.runLater(() -> imageViewSent.setImage(fxImage));

                    // Wait for 33ms to make it 30 frames per second
                    long elapsedTime = System.currentTimeMillis() - startTime;
                    long sleepTime = Math.max(33 - elapsedTime, 0); // Make sure we don't sleep negative time
                    Thread.sleep(sleepTime);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            grabber.stop();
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
