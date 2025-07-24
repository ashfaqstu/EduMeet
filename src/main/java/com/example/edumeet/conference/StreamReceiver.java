package com.example.edumeet.conference;


import javax.sound.sampled.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import javax.imageio.ImageIO;

public class StreamReceiver implements Runnable {
    private final DataInputStream in;

    public StreamReceiver(DataInputStream in) {
        this.in = in;
    }

    @Override
    public void run() {
        try {
            SourceDataLine speaker = null;
            AudioFormat format = new AudioFormat(44100.0f, 16, 1, true, true);
            speaker = AudioSystem.getSourceDataLine(format);
            speaker.open(format);
            speaker.start();

            while (!Thread.currentThread().isInterrupted()) {
                String type = in.readUTF();
                int len = in.readInt();
                byte[] data = new byte[len];
                in.readFully(data);

                switch (type) {
                    case "VIDEO":
                        BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
                    case "SCREEN":
                        //BufferedImage img = ImageIO.read(new ByteArrayInputStream(data));
                        // TODO: Update ImageView in JavaFX on FX thread
                        break;
                    case "AUDIO":
                        speaker.write(data, 0, len);
                        break;
                    default:
                        System.out.println("Unknown type: " + type);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

