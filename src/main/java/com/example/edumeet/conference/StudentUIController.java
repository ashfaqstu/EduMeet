package com.example.edumeet.conference;

import com.example.edumeet.conference.ScreenSender;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;

import javax.sound.sampled.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import javax.imageio.ImageIO;

public class StudentUIController {
    @FXML
    private ImageView videoView;
    @FXML
    private ImageView screenView;

    private DataInputStream in;
    private DataOutputStream out;

    public void initialize() {
        try {
            Socket socket = new Socket("127.0.0.1", 12345);
            BufferedInputStream bis = new BufferedInputStream(socket.getInputStream());
            in = new DataInputStream(bis);
            out = new DataOutputStream(socket.getOutputStream());
            // Use try-with-resources for the socket and streams if possible
            // However, since 'in' and 'out' are used in other threads and class methods,
            // you cannot use try-with-resources directly here without refactoring.
            // If you want to use try-with-resources, you would need to refactor the code
            // so that all usage of 'in', 'out', and 'socket' are within the try block's scope.
            // For now, ensure you close them in closeResources().

            // new Thread(new VideoSender(out)).start();
            new Thread(new AudioSender(out)).start();
            System.out.println("Audio Sender started");
//            new Thread(new ScreenSender(out)).start();
//            System.out.println("SS sender started");
            new Thread(new VideoSender(out)).start();
            System.out.println("SS sender started");

            new Thread(() -> receiveStream()).start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Add a method to close resources when done
    public void closeResources() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            // If you keep a reference to the socket, close it here as well
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void receiveStream() {
        try {
            AudioFormat format = new AudioFormat(44100.0f, 16, 1, true, true);
            SourceDataLine speaker = AudioSystem.getSourceDataLine(format);
            speaker.open(format);
            speaker.start();

            while (true) {
                String type = in.readUTF();
                int len = in.readInt();
                byte[] data = new byte[len];
                in.readFully(data);

                switch (type) {
                    case "VIDEO":
                        BufferedImage vImg = ImageIO.read(new ByteArrayInputStream(data));
                        updateImageView(videoView, vImg);
                        break;
                    case "SCREEN":
                        BufferedImage sImg = ImageIO.read(new ByteArrayInputStream(data));
                        updateImageView(screenView, sImg);
                        break;
                    case "AUDIO":
                        speaker.write(data, 0, len);
                        break;
                    default:
                        System.out.println("Unknown stream type: " + type);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateImageView(ImageView view, BufferedImage img) {
        Platform.runLater(() -> {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try {
                ImageIO.write(img, "png", baos);
                Image fxImg = new Image(new ByteArrayInputStream(baos.toByteArray()));
                view.setImage(fxImg);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}
