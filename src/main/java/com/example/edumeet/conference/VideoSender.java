package com.example.edumeet.conference;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamException;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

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
             while (true) {
                 BufferedImage image = webcam.getImage();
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
