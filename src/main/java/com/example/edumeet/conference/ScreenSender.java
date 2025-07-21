package com.example.edumeet.conference;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

import javax.imageio.ImageIO;

public class ScreenSender implements Runnable {
    private final DataOutputStream out;

    public ScreenSender(DataOutputStream out) {
        this.out = out;
    }

    @Override
    public void run() {
        try {
            Robot robot = new Robot();
            Rectangle screen = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
            while (true) {
                BufferedImage screenshot = robot.createScreenCapture(screen);



                // Resize screenshot to lower resolution (e.g., 640x360)
                int targetWidth = 640;
                int targetHeight = 360;
                Image scaledImage = screenshot.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
                BufferedImage resizedScreenshot = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = resizedScreenshot.createGraphics();
                g2d.drawImage(scaledImage, 0, 0, null);
                g2d.dispose();
                screenshot = resizedScreenshot;



                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(screenshot, "jpg", baos);
                byte[] bytes = baos.toByteArray();

                synchronized (out) {
                    out.writeUTF("SCREEN");
                    out.writeInt(bytes.length);
                    out.write(bytes);
                    out.flush();
                }
                Thread.sleep(100); // 10fps
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

