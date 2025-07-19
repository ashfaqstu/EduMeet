package com.example;

// import org.opencv.core.*;
// import org.opencv.imgcodecs.Imgcodecs;
// import org.opencv.videoio.VideoCapture;

// import java.io.*;

// public class VideoSender implements Runnable {
//     private final DataOutputStream out;
    

//     public VideoSender(DataOutputStream out) {
//         this.out = out;
//         System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
//     }

//     @Override
//     public void run() {
//         VideoCapture camera = new VideoCapture(0);
//         Mat frame = new Mat();
//         while (camera.isOpened()) {
//             camera.read(frame);
//             MatOfByte buffer = new MatOfByte();
//             Imgcodecs.imencode(".jpg", frame, buffer);
//             byte[] bytes = buffer.toArray();
//             try {
//                 synchronized (out) {
//                     out.writeUTF("VIDEO");
//                     out.writeInt(bytes.length);
//                     out.write(bytes);
//                     out.flush();
//                 }
//                 Thread.sleep(33);
//             } catch (Exception e) {
//                 e.printStackTrace();
//             }
//         }
//         camera.release();
//     }
// }
