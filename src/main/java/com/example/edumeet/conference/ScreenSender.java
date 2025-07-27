package com.example.edumeet.conference;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.util.Iterator;

public class ScreenSender implements Runnable {
    private final DataOutputStream out;
    private volatile boolean running = true;
    private static int MAX_WIDTH = 640; // Maximum width for screen sharing
    private static float COMPRESSION_QUALITY = 0.2f; // 50% quality - good balance
    public static int timeGap=20;
    private static final int FRAME_DELAY = 100; // 5 FPS - enough for screen sharing

    public ScreenSender(DataOutputStream out) {
        this.out = out;
    }

    @Override
    public void run() {
        try {
            running = true;
            Robot robot = new Robot();
            Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
            
            while (running && !Thread.currentThread().isInterrupted()) {
                // 1. Capture screenshot

                BufferedImage screenshot = robot.createScreenCapture(screenRect);



                // Resize screenshot to lower resolution (e.g., 640x360)
                // int targetWidth = 640;
                // int targetHeight = 360;
                // Image scaledImage = screenshot.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
                // BufferedImage resizedScreenshot = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                // Graphics2D g2d = resizedScreenshot.createGraphics();
                // g2d.drawImage(scaledImage, 0, 0, null);
                // g2d.dispose();
                // screenshot = resizedScreenshot;



                
                // 2. Scale down if needed
                BufferedImage scaledImage = scaleImage(screenshot);
                
                // 3. Compress with better quality control
                byte[] imageBytes = compressImage(scaledImage);
                
                // 4. Send data
                
                // ByteArrayOutputStream baos = new ByteArrayOutputStream();
                // ImageIO.write(screenshot, "jpg", baos);
                // byte[] imageBytes = baos.toByteArray();
                synchronized (out) {
                    out.writeUTF("SCREEN");
                    out.writeInt(imageBytes.length);
                    out.write(imageBytes);
                    out.flush();
                }
                
                // 5. Control frame rate
                Thread.sleep(FRAME_DELAY);
            }

            try {
                // Send VIDEO_STOP signal to all clients
                System.out.println("Stopping screen sender");
                synchronized (out) {
                    out.writeUTF("SCREEN_STOP");
                    out.writeInt(0); // No data
                    out.flush();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            
        } catch (InterruptedException e) {
            // Expected when stopping the thread
            try {
                // Send VIDEO_STOP signal to all clients
                System.out.println("Stopping screen sender");
                synchronized (out) {
                    out.writeUTF("SCREEN_STOP");
                    out.writeInt(0); // No data
                    out.flush();
                }
            } catch (IOException ee) {
                ee.printStackTrace();
            }
            System.out.println("Screen sender stopped");
        } catch (Exception e) {
            System.out.println("Screen sharing error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private BufferedImage scaleImage(BufferedImage original) {
        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();
        
        // If image is already small enough, don't scale

        
        // Calculate new dimensions maintaining aspect ratio
        int newWidth = MAX_WIDTH;
        int newHeight = (int)(originalHeight * ((double)MAX_WIDTH / originalWidth));
        
        // Create scaled version
        BufferedImage scaled = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = scaled.createGraphics();
        
        // Use better quality scaling
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        // Draw scaled image
        g2d.drawImage(original, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        
        return scaled;
    }
    
    private byte[] compressImage(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();;
        // Get JPG writer
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            // Fallback to standard method if no writer available
            ImageIO.write(image, "jpg", baos);
            return baos.toByteArray();
        }
        
        // Use first available writer with quality control
        ImageWriter writer = writers.next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        
        // Enable compression quality control
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(COMPRESSION_QUALITY);
        
        // Write compressed image
        ImageOutputStream ios = ImageIO.createImageOutputStream(baos);
        writer.setOutput(ios);
        writer.write(null, new IIOImage(image, null, null), param);
        
        // Clean up
        ios.close();
        writer.dispose();
        
        return baos.toByteArray();
    }
    
    public void stop() {
        running = false;
        try {
            // Send VIDEO_STOP signal to all clients
            synchronized (out) {
                out.writeUTF("SCREEN_STOP");
                out.writeInt(0); // No data
                out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

