package com.example.edumeet.conference;

import com.example.edumeet.App;
import com.example.edumeet.conference.ScreenSender;
import com.example.edumeet.models.LiveClass;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.sound.sampled.*;


import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import javax.imageio.ImageIO;

public class StudentUIController {
    @FXML
    private ImageView screenPanel;
    @FXML
    private ImageView videoPanel;

    private DataInputStream inAudio,inVideo,inScreen;
    private DataOutputStream outAudio,outVideo,outScreen;

    @FXML
    private ToggleButton audioButton;
    private Thread audioThread,audioStreamThread,videoStreamThread,screenStreamThread;
    private AudioSender audioSender;

    private boolean videoOn;
    private boolean screenOn;

    private LiveClass liveClass;
    private Socket audioSocket, videoSocket, screenSocket; 
    private Stage stage;
//    StudentUIController(Stage stage){
//        this.stage=stage;
//    }
    @FXML
    private StackPane rootNode;
    @FXML
    private javafx.scene.shape.Polygon multiButton;
    public void init(LiveClass liveClass,Stage stage) {
        multiButton.setOnMouseEntered(event -> {
            multiButton.setOpacity(0.8);
        });
        multiButton.setOnMouseEntered(event -> {
            multiButton.setOpacity(0.8);
        });
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.8), rootNode);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        multiButton.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                fadeOut.play();

                fadeOut.setOnFinished(e -> {
                    stage.setIconified(true);
                });
            }
        });


        stage.iconifiedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {

                FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.8), rootNode);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            }
        });


        multiButton.setOnMouseExited(event -> {
            multiButton.setOpacity(0.3);
        });
        multiButton.setOnMouseExited(event -> {
            multiButton.setOpacity(0.3);
        });
        this.liveClass = liveClass;
        this.stage = stage;
        int audioPort = liveClass.getTeacherAudioPort();
        int videoPort = liveClass.getTeacherVideoPort();
        int screenPort = liveClass.getTeacherScreenPort();
        String teacherIp = liveClass.getTeacherIp();
        Rectangle rectangle = new Rectangle((int) screenPanel.getFitWidth(), (int) screenPanel.getFitHeight());
        

        try {
            System.out.println("connecting audio");
            audioSocket = new Socket(teacherIp, audioPort);
            System.out.println("connected audio to " + teacherIp + " on port " + audioPort);
            
            BufferedInputStream abis = new BufferedInputStream(audioSocket.getInputStream());
            inAudio = new DataInputStream(abis);
            outAudio = new DataOutputStream(audioSocket.getOutputStream());
            audioSender=new AudioSender(outAudio);

            audioStreamThread= new Thread(() -> receiveAudioStream());
            audioStreamThread.setDaemon(true);
            App.allThreads.get("AUDIO").add(audioStreamThread);
            audioStreamThread.start();

            System.out.println("connecting video");
            videoSocket = new Socket(teacherIp, videoPort);
            System.out.println("connected video to " + teacherIp + " on port " + videoPort);
            BufferedInputStream vbis = new BufferedInputStream(videoSocket.getInputStream());
            inVideo = new DataInputStream(vbis);
            outVideo = new DataOutputStream(videoSocket.getOutputStream());

            videoStreamThread = new Thread(() -> receiveVideoStream());
            videoStreamThread.setDaemon(true);
            App.allThreads.get("VIDEO").add(videoStreamThread);
            videoStreamThread.start();

            System.out.println("connecting screen");
            screenSocket = new Socket(teacherIp, screenPort);
            System.out.println("connected screen to " + teacherIp + " on port " + screenPort);

            BufferedInputStream sbis = new BufferedInputStream(screenSocket.getInputStream());
            inScreen = new DataInputStream(sbis);
            outScreen = new DataOutputStream(screenSocket.getOutputStream());
            screenStreamThread = new Thread(() -> receiveScreenStream());
            screenStreamThread.setDaemon(true);
            App.allThreads.get("SCREEN").add(screenStreamThread);
            screenStreamThread.start();






            } catch (IOException e) {
                e.printStackTrace();
            }


    }

    private double xOffset = 0;
    private double yOffset = 0;
    @FXML
    private void multiPressed(MouseEvent event) {
        if (event.isPrimaryButtonDown()) {  // Ensure it's the primary mouse button
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        }
    }
    @FXML
    private void multiDragged(MouseEvent event) {
        if (event.isPrimaryButtonDown()) {

            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        }
    }
    @FXML
    public void leaveAction(){
        try{
            if (audioStreamThread != null && audioStreamThread.isAlive()) {
                audioStreamThread.interrupt();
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
            stage.close(); 
        }
    }
    @FXML
    private void onClickAudio(ActionEvent event) {
        if(audioButton.isSelected()){
            audioButton.setText("Stop Audio");
            audioThread = new Thread(audioSender);
            audioThread.setDaemon(true);
            App.allThreads.get("AUDIO").add(audioThread);
            audioThread.start();
            System.out.println("Audio Sender started");
        }
        else {
            audioButton.setText("Start Audio");
            if (audioThread != null && audioThread.isAlive()) {
                audioSender.closeFunction(audioThread);
                App.allThreads.get("AUDIO").remove(audioThread);
                System.out.println("Audio Sender stopped");
            }
        }
    }


    // Add a method to close resources when done
    public void closeResources() {
        try {
            if (inAudio != null) inAudio.close();
            if (outAudio != null) outAudio.close();
            if (audioSocket != null) audioSocket.close();
            if (videoSocket != null) videoSocket.close();
            if (screenSocket != null) screenSocket.close();
            // If you keep a reference to the socket, close it here as well
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void receiveAudioStream() {
        try {
            AudioFormat format = new AudioFormat(44100.0f, 16, 1, true, true);
            SourceDataLine speaker = AudioSystem.getSourceDataLine(format);
            speaker.open(format);
            speaker.start();

            while (true) {
                String type = inAudio.readUTF();
                int len = inAudio.readInt();
                byte[] data = new byte[len];
                inAudio.readFully(data);

                if ("AUDIO".equals(type)) {
                    speaker.write(data, 0, len);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void receiveVideoStream() {
        try {
            while (true) {
                String type = inVideo.readUTF();
                int len = inVideo.readInt();
                byte[] data = new byte[len];
                inVideo.readFully(data);

                if ("VIDEO".equals(type)) {
                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
                    updateImageView(videoPanel, img);
                }else if ("VIDEO_STOP".equals(type)) {
                    setDefaultImage(videoPanel);
                    // break;
                }else {
                    System.out.println("Video Unknown stream type: " + type);
                }
            }
            // System.out.println("Video stream ended");
        } catch (Exception e) {
            e.printStackTrace();
            setDefaultImage(videoPanel);
        }finally{
            Platform.runLater(() -> {
                Image defaultImage = new Image(getClass().getResource("/images/backgrounddoodle.png").toExternalForm());
                videoPanel.setImage(defaultImage);
            });
        }
    }
    private void receiveScreenStream() {
        try {
            while (true) {
                String type = inScreen.readUTF();
                int len = inScreen.readInt();
                byte[] data = new byte[len];
                if(len > 0){
                    inScreen.readFully(data);
                }

                // System.out.println(type);
                // System.out.println(len);

                if ("SCREEN".equals(type)) {
                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
                    updateImageView(screenPanel, img);
                }else if( "SCREEN_STOP".equals(type)) {
                    System.out.println("Screen stream ended");
                    setDefaultImage(screenPanel);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            setDefaultImage(screenPanel);
        }finally{
            Platform.runLater(() -> {
                Image defaultImage = new Image(getClass().getResource("/images/backgrounddoodle.png").toExternalForm());
                screenPanel.setImage(defaultImage);
            });
        }
    }

//    private void receiveStream() {
//        try {
//            AudioFormat format = new AudioFormat(44100.0f, 16, 1, true, true);
//            SourceDataLine speaker = AudioSystem.getSourceDataLine(format);
//            speaker.open(format);
//            speaker.start();
//
//            while (true) {
//                String type = in.readUTF();
//                int len = in.readInt();
//                byte[] data = new byte[len];
//                in.readFully(data);
//
//                switch (type) {
//                    case "VIDEO":
//                        BufferedImage vImg = ImageIO.read(new ByteArrayInputStream(data));
//                        updateImageView(videoPanel, vImg);
//                        break;
//                    case "SCREEN":
//                        BufferedImage sImg = ImageIO.read(new ByteArrayInputStream(data));
//                        updateImageView(screenPanel, sImg);
//                        break;
//                    case "AUDIO":
//                        speaker.write(data, 0, len);
//                        break;
//                    default:
//                        System.out.println("Unknown stream type: " + type);
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    private void setDefaultImage(ImageView view) {
        Platform.runLater(() -> {
            Image defaultImage = new Image(getClass().getResource("/images/backgrounddoodle.png").toExternalForm());
            view.setImage(defaultImage);

        });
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
