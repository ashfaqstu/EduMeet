package com.example.edumeet.conference;

import com.example.edumeet.conference.ScreenSender;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;

import javax.sound.sampled.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import javax.imageio.ImageIO;

public class TeacherUIController {
    @FXML
    private ImageView videoPanel;
    @FXML
    private ImageView screenPanel;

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
//            new Thread(new AudioSender(out)).start();
//            System.out.println("Audio Sender started");

        audioSender=new AudioSender(out);
        videoSender=new VideoSender(out);
        screenSender=new ScreenSender(out);

            new Thread(() -> receiveStream()).start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private ToggleButton audioButton,videoButton,screenButton;
    private Thread audioThread, videoThread, screenThread;
    private AudioSender audioSender;
    private ScreenSender screenSender;
    private VideoSender videoSender;
    @FXML
    private void onClickAudio(){
        if (audioButton.isSelected()) {
            audioButton.setText("Stop Audio");
            audioThread = new Thread(audioSender);
            audioThread.start();
            System.out.println("Audio sender started");
        } else {
            audioButton.setText("Start Audio");
            if (audioThread != null && audioThread.isAlive()) {
                audioSender.closeFunction(audioThread);// Interrupt the thread to stop it
                System.out.println("Audio sender stopped");
            }
        }

    }
    @FXML
    private void onClickVideo() {
        if (videoButton.isSelected()) {
            videoButton.setText("Stop Video");
            videoThread=new Thread(videoSender);
            videoThread.start();
            System.out.println("SS sender started");
        } else {
            videoButton.setText("Start Video");
            if (videoThread != null && videoThread.isAlive()) {
                videoSender.closeFunction(videoThread); // Interrupt the thread to stop it
                System.out.println("Video sender stopped");
            }
        }
    }

    @FXML
    private void onClickScreen() {
        if (screenButton.isSelected()) {
            screenButton.setText("Stop Screen");
            screenThread=new Thread(screenSender);
            screenThread.start();
            System.out.println("SS sender started");
        } else {
            screenButton.setText("Start Screen");
            if (screenThread != null && screenThread.isAlive()) {
                screenThread.interrupt(); // Interrupt the thread to stop it
                System.out.println("SS sender stopped");
            }
        }
    }
    @FXML
    public void leaveAction() {
        try {
            if (audioThread != null && audioThread.isAlive()) {
                audioSender.closeFunction(audioThread);
            }
            if (videoThread != null && videoThread.isAlive()) {
                videoSender.closeFunction(videoThread);
            }
            if (screenThread != null && screenThread.isAlive()) {
                screenThread.interrupt();
            }
            closeResources();
            // Close the stage or perform any other cleanup
        } catch (Exception e) {
            e.printStackTrace();
        }
        Stage stage = (Stage) audioButton.getScene().getWindow();
        if (stage != null) {
            stage.close(); // Close the current stage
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
                       // System.out.println("video data received");
                        BufferedImage vImg = ImageIO.read(new ByteArrayInputStream(data));
                        updateImageView(videoPanel, vImg);
                        break;
                    case "SCREEN":
                        BufferedImage sImg = ImageIO.read(new ByteArrayInputStream(data));
                        updateImageView(screenPanel, sImg);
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
