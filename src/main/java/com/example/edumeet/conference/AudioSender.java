package com.example.edumeet.conference;

import javax.sound.sampled.*;
import java.io.DataOutputStream;

public class AudioSender implements Runnable {
    private final DataOutputStream out;
    TargetDataLine mic;
    public AudioSender(DataOutputStream out) {
        this.out = out;
    }
    public void closeFunction(Thread t){
        t.interrupt();
        if (mic != null && mic.isOpen()) {
            mic.close();
        }

    }
    @Override
    public void run() {
        AudioFormat format = new AudioFormat(44100.0f, 16, 1, true, true);

        try {
            mic = AudioSystem.getTargetDataLine(format);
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
            mic.close();
        }
    }
}
