package com.example.edumeet.conference;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamException;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.Buffer;

 public class VideoSender implements Runnable {
     private final DataOutputStream out;

     public VideoSender(DataOutputStream out) {
         this.out = out;
     }
     Webcam webcam = null;
     public void closeFunction(Thread t){
         t.interrupt();
            if (webcam != null && webcam.isOpen()) {
                webcam.close();
            }

     }
     @Override
     public void run() {

         try {
             webcam = Webcam.getDefault();
             webcam.open();
             while (!Thread.currentThread().isInterrupted()) {
                 if (webcam == null) {
                     System.out.println("No webcam detected");
                     return;
                 }
                 // Capture the image from the webcam
                // BufferedImage image = webcam.getImage();

                 BufferedImage originalImage = webcam.getImage();
                 int targetWidth = 320; // Lower resolution width
                 int targetHeight = 240; // Lower resolution height
                 Image scaledImage = originalImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
                 BufferedImage image = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                 Graphics2D g2d = image.createGraphics();
                 g2d.drawImage(scaledImage, 0, 0, null);
                 g2d.dispose();
                 ByteArrayOutputStream baos = new ByteArrayOutputStream();
                 ImageIO.write(image, "jpg", baos);
                 byte[] bytes = baos.toByteArray();

                 synchronized (out) {
                     out.writeUTF("VIDEO");
                     out.writeInt(bytes.length);
                     out.write(bytes);
                     out.flush();
                 }
                 Thread.sleep(10); // 10fps
             }
         } catch (InterruptedException | IOException e) {
             System.out.println("Video sender interrupted or IO error: " );

         }
     }
 }
