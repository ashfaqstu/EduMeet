package com.example;

import javax.sound.sampled.*;
import java.io.DataOutputStream;

public class AudioSender implements Runnable {
    private final DataOutputStream out;

    public AudioSender(DataOutputStream out) {
        this.out = out;
    }

    @Override
    public void run() {
        AudioFormat format = new AudioFormat(44100.0f, 16, 1, true, true);
        try {
            TargetDataLine mic = AudioSystem.getTargetDataLine(format);
            mic.open(format);
            mic.start();

            byte[] buffer = new byte[4096];
            while (true) {
                int count = mic.read(buffer, 0, buffer.length);
                if (count > 0) {
                    synchronized (out) {
                        out.writeUTF("AUDIO");
                        out.writeInt(count);
                        out.write(buffer, 0, count);
                        out.flush();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
