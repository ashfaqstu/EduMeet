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

