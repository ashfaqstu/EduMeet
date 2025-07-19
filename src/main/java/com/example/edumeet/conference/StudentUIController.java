package com.example.edumeet.conference;

import com.example.edumeet.conference.ScreenSender;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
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

public class StudentUIController {
    @FXML
    private ImageView screenPanel;
    @FXML
    private ImageView videoPanel;

    private DataInputStream in;
    private DataOutputStream out;

    @FXML
    private ToggleButton audioButton;
    private Thread audioThread,streamThread;
    private AudioSender audioSender;
    public void initialize() {
        try {
            Socket socket = new Socket("127.0.0.1", 12345);
            BufferedInputStream bis = new BufferedInputStream(socket.getInputStream());
            in = new DataInputStream(bis);
            out = new DataOutputStream(socket.getOutputStream());
            audioSender=new AudioSender(out);

            streamThread= new Thread(() -> receiveStream());
            streamThread.start();
            } catch (IOException e) {
                e.printStackTrace();
            }
    }
    @FXML
    public void leaveAction(){
        try{
            if (streamThread != null && streamThread.isAlive()) {
                streamThread.interrupt();
            }
            if (audioThread != null && audioThread.isAlive()) {
                audioSender.closeFunction(audioThread);
            }
            closeResources();
            Stage stage = (Stage) audioButton.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Stage stage = (Stage) audioButton.getScene().getWindow();
        if (stage != null) {
            stage.close(); // Close the current stage
        }
    }
    @FXML
    private void onClickAudio(ActionEvent event) {
        if(audioButton.isSelected()){
            audioButton.setText("Stop Audio");
            audioThread = new Thread(audioSender);
            audioThread.start();
            System.out.println("Audio Sender started");
        }
        else {
            audioButton.setText("Start Audio");
            if (audioThread != null && audioThread.isAlive()) {
                audioSender.closeFunction(audioThread);
                System.out.println("Audio Sender stopped");
            }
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
