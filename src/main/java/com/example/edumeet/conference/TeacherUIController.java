package com.example.edumeet.conference;

//import com.example.edumeet.conference.ScreenSender;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import javax.sound.sampled.*;

import com.almasb.fxgl.net.Server;
import com.example.edumeet.App;
import com.example.edumeet.ClassroomConferenceServer;
import com.example.edumeet.Router;
import com.example.edumeet.ServerHandler;
import com.example.edumeet.SessionTracker;
import com.example.edumeet.models.LiveClass;
import javafx.util.Duration;

import java.awt.image.BufferedImage;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

public class TeacherUIController {
    @FXML
    private ImageView videoPanel;
    @FXML
    private ImageView screenPanel;

    private DataInputStream inAudio, inVideo, inScreen;
    private DataOutputStream outAudio, outVideo, outScreen;
    private Stage stage;
    private Socket audioSocket, videoSocket, screenSocket; 

    List<Thread> threads = new ArrayList<>();

    private LiveClass liveClass;
    private ClassroomConferenceServer classroomConferenceServer;

    public void setLiveClass(LiveClass liveClass) {
        this.liveClass = liveClass;
    }
    public void setStage(Stage stage) {
        this.stage = stage;
    }
    @FXML
    private Polygon multiButton;
    public void init(ClassroomConferenceServer classroomConferenceServer) {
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

        this.classroomConferenceServer = classroomConferenceServer;
        String teacherIp = ClassroomConferenceServer.getTeacherIp();
        int teacherVideoPort = classroomConferenceServer.getVideoPort();
        int teacherAudioPort = classroomConferenceServer.getAudioPort();
        int teacherScreenPort = classroomConferenceServer.getScreenPort();
        try {
            audioSocket = new Socket(teacherIp, teacherAudioPort);

            BufferedInputStream bis = new BufferedInputStream(audioSocket.getInputStream());
            inAudio = new DataInputStream(bis);
            outAudio = new DataOutputStream(audioSocket.getOutputStream());

            videoSocket = new Socket(teacherIp, teacherVideoPort);
            BufferedInputStream vbis = new BufferedInputStream(videoSocket.getInputStream());
            inVideo = new DataInputStream(vbis);
            outVideo = new DataOutputStream(videoSocket.getOutputStream());

            screenSocket = new Socket(teacherIp, teacherScreenPort);
            BufferedInputStream sbis = new BufferedInputStream(screenSocket.getInputStream());
            inScreen = new DataInputStream(sbis);
            outScreen = new DataOutputStream(screenSocket.getOutputStream());



            audioSender=new AudioSender(outAudio);
            videoSender=new VideoSender(outVideo);
            screenSender=new ScreenSender(outScreen);

            Thread receiveAudioThread = new Thread(() -> receiveAudioStream());
            Thread receiveVideoThread = new Thread(() -> receiveVideoStream());
            Thread receiveScreenThread = new Thread(() -> receiveScreenStream());
            Thread pingServerThread = new Thread(() -> pingServer());

            receiveAudioThread.setDaemon(true);
            App.allThreads.get("AUDIO").add(receiveAudioThread);
            threads.add(receiveAudioThread);

            receiveVideoThread.setDaemon(true);
            App.allThreads.get("VIDEO").add(receiveVideoThread);
            threads.add(receiveVideoThread);
            
            receiveScreenThread.setDaemon(true);
            App.allThreads.get("SCREEN").add(receiveScreenThread);
            threads.add(receiveScreenThread);

            pingServerThread.setDaemon(true);
            App.allThreads.get("PING").add(pingServerThread);
            threads.add(pingServerThread);


            receiveAudioThread.start();
            receiveVideoThread.start();
            receiveScreenThread.start();
            pingServerThread.start();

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
            
            audioThread.setDaemon(true);
            App.allThreads.get("AUDIO").add(audioThread);
            threads.add(audioThread);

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

            videoThread.setDaemon(true);
            App.allThreads.get("VIDEO").add(videoThread);
            threads.add(videoThread);

            videoThread.start();
            System.out.println("Video sender started");
        } else {
            videoButton.setText("Start Video");
            if (videoThread != null && videoThread.isAlive()) {
                videoSender.closeFunction(videoThread); // Interrupt the thread to stop it
                System.out.println("Video sender stopped");
            }
            Platform.runLater(() -> {
                Image defaultImage = new Image(getClass().getResource("/images/backgrounddoodle.png").toExternalForm());
                videoPanel.setImage(defaultImage);
            });
        }
    }

    @FXML
    private void onClickScreen() {
        if (screenButton.isSelected()) {
            screenButton.setText("Stop Screen");
            screenThread=new Thread(screenSender);

            screenThread.setDaemon(true);
            App.allThreads.get("SCREEN").add(screenThread);
            threads.add(screenThread);

            screenThread.start();
            System.out.println("SS sender started");
        } else {
            screenButton.setText("Start Screen");
            if (screenThread != null && screenThread.isAlive()) {
                screenThread.interrupt(); // Interrupt the thread to stop it
                screenSender.stop();
                System.out.println("SS sender stopped");
            }
            Platform.runLater(() -> {
                Image defaultImage = new Image(getClass().getResource("/images/backgrounddoodle.png").toExternalForm());
                screenPanel.setImage(defaultImage);
            });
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

            threads.forEach(Thread::interrupt);
            
            
            closeResources();

            classroomConferenceServer.closeThreads();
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
            if (inAudio != null) inAudio.close();
            if (outAudio != null) outAudio.close();
            if (inVideo != null) inVideo.close();
            if (outVideo != null) outVideo.close();
            if (inScreen != null) inScreen.close();
            if (outScreen != null) outScreen.close();
            if (audioSocket != null) audioSocket.close();
            if (videoSocket != null) videoSocket.close();
            if (screenSocket != null) screenSocket.close();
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

            while (!Thread.currentThread().isInterrupted()) {
                String type = inAudio.readUTF();
                int len = inAudio.readInt();
                byte[] data = new byte[len];
                inAudio.readFully(data);
                if("AUDIO".equals(type))
                {
                    speaker.write(data, 0, len);
                }
                else {
                    System.out.println("Audio Unknown stream type: " + type);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
//    boolean received = false;
//    int current_time, previous_time = 0;
    private void receiveScreenStream() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String type = inScreen.readUTF();
                int len = inScreen.readInt();
                byte[] data = new byte[len];
                inScreen.readFully(data);
                
//                current_time= (int) System.currentTimeMillis();
//                if(!received) {
//                    System.out.println("Screen stream started");
//                    previous_time = current_time;
//                    received = true;
//                }
//                else{
//                    ScreenSender.timeGap= current_time - previous_time;
//                    previous_time = current_time;
//                }

                if ("SCREEN".equals(type)) {
                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
                    updateImageView(screenPanel, img);
                }else if( "SCREEN_STOP".equals(type)) {
                    System.out.println("Screen stream ended");
                    setDefaultImage(screenPanel);
                }else {
                    System.out.println("Screen Unknown stream type: " + type);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }finally{
            Platform.runLater(() -> {
                Image defaultImage = new Image(getClass().getResource("/images/backgrounddoodle.png").toExternalForm());
                screenPanel.setImage(defaultImage);
            });
        }
    }
    private void receiveVideoStream() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String type = inVideo.readUTF();
                int len = inVideo.readInt();
                byte[] data = new byte[len];
                inVideo.readFully(data);

                if ("VIDEO".equals(type)) {
                    BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
                    updateImageView(videoPanel, img);
                } else if( "VIDEO_STOP".equals(type)) {
                    System.out.println("Video stream ended");
                    setDefaultImage(videoPanel);
                } else {
                    System.out.println("Video Unknown stream type: " + type);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }finally{
            Platform.runLater(() -> {
                Image defaultImage = new Image(getClass().getResource("/images/backgrounddoodle.png").toExternalForm());
                videoPanel.setImage(defaultImage);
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
//                       // System.out.println("video data received");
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





    void pingServer() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                
                try{
                    ServerHandler.pingClass(SessionTracker.getSessionId(), liveClass);
                }catch (Exception e) {
                    leaveAction();   
                    return;
                }
                Thread.sleep(2000); // Ping every 2 seconds
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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
    @FXML
    StackPane rootNode;
//    @FXML
//    private void multiButtonClicked(MouseEvent event) {
//        if (event.getClickCount() == 2) {
//            //tage stage = (Stage) videoPanel.getScene().getWindow();
//            //stage.setIconified(true);
//
//            FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.8), rootNode);
//            fadeOut.setFromValue(1.0);
//            fadeOut.setToValue(0.0);
//            fadeOut.play();
//
//
//            fadeOut.setOnFinished(e -> {
//                stage.setIconified(true);
//            });
//        }
//    }
    private double xOffset = 0;
    private double yOffset = 0;
    @FXML
    private void multiPressed(MouseEvent event) {
        if (event.isPrimaryButtonDown()) {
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

    
}
