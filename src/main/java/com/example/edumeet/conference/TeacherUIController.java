package com.example.edumeet.conference;

//import com.example.edumeet.conference.ScreenSender;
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

    private DataInputStream inAudio, inVideo, inScreen;
    private DataOutputStream outAudio, outVideo, outScreen;

    public void initialize() {
        try {
            Socket audioSocket = new Socket("127.0.0.1", 55556);

            BufferedInputStream bis = new BufferedInputStream(audioSocket.getInputStream());
            inAudio = new DataInputStream(bis);
            outAudio = new DataOutputStream(audioSocket.getOutputStream());

            Socket videoSocket = new Socket("127.0.0.1", 55555);
            BufferedInputStream vbis = new BufferedInputStream(videoSocket.getInputStream());
            inVideo = new DataInputStream(vbis);
            outVideo = new DataOutputStream(videoSocket.getOutputStream());

            Socket screenSocket = new Socket("127.0.0.1", 55557);
            BufferedInputStream sbis = new BufferedInputStream(screenSocket.getInputStream());
            inScreen = new DataInputStream(sbis);
            outScreen = new DataOutputStream(screenSocket.getOutputStream());



        audioSender=new AudioSender(outAudio);
        videoSender=new VideoSender(outVideo);
        screenSender=new ScreenSender(outScreen);
        new Thread(() -> receiveAudioStream()).start();
        new Thread(() -> receiveVideoStream()).start();
        new Thread(() -> receiveScreenStream()).start();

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
            System.out.println("Video sender started");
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
            if (inAudio != null) inAudio.close();
            if (outAudio != null) outAudio.close();
            if (inVideo != null) inVideo.close();
            if (outVideo != null) outVideo.close();
            if (inScreen != null) inScreen.close();
            if (outScreen != null) outScreen.close();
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
            while (true) {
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
                } else {
                    System.out.println("Screen Unknown stream type: " + type);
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
                } else {
                    System.out.println("Video Unknown stream type: " + type);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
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
