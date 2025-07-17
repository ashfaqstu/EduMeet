package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class WebController implements Initializable {
    private Socket socket;
    private ObjectInputStream in;
    private boolean connected = false;

    @FXML
    private ImageView image;


    @FXML
    private void onClick(MouseEvent event) throws IOException {
        if (!connected) {
            socket = new Socket("localhost", 8888);
            in = new ObjectInputStream(socket.getInputStream());
            connected = true;
        }

        receiveImageInBackground();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        Image ima = new Image(getClass().getResource("/images/arise.png").toExternalForm());
        image.setImage(ima);
    }


    private void receiveImageInBackground() {

        Thread imageReceivingThread = new Thread(() -> {
            try {
                while (true) {

                    byte[] imageBytes = (byte[]) in.readObject();


                    BufferedImage bufferedImage = byteArrayToBufferedImage(imageBytes);


                    WritableImage javafxImage = new WritableImage(bufferedImage.getWidth(), bufferedImage.getHeight());
                    javafx.scene.image.PixelWriter pixelWriter = javafxImage.getPixelWriter();

                    for (int x = 0; x < bufferedImage.getWidth(); x++) {
                        for (int y = 0; y < bufferedImage.getHeight(); y++) {
                            int argb = bufferedImage.getRGB(x, y);
                            pixelWriter.setArgb(x, y, argb);
                        }
                    }


                    javafx.application.Platform.runLater(() -> image.setImage(javafxImage));

                }
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        });


        imageReceivingThread.setDaemon(true);  // Ensures the thread doesn't block app exit
        imageReceivingThread.start();
    }


    private BufferedImage byteArrayToBufferedImage(byte[] imageData) {
        try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageData)) {
            return ImageIO.read(byteArrayInputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
