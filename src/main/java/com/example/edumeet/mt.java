package com.example.edumeet;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;

import static java.nio.file.StandardWatchEventKinds.ENTRY_CREATE;

public class mt extends Thread {
    private final AskImageGeneration img;

    public mt(AskImageGeneration img) {
        this.img = img;
    }

    @Override
    public void run() {
        try {
            // 1. Wait for a new file to appear:
            Path newImage = watchForNewFile("D:/Javafx/demo/src/main/resources/gen");

            // 2. Read bytes, retrying if still locked:
            byte[] imageBytes = readWhenReady(newImage, /*maxRetries=*/10, /*delayMs=*/200);

            // 3. Wrap and hand off:
            try (var bais = new ByteArrayInputStream(imageBytes)) {
                img.imageload(bais);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            // handle shutdown if desired
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path watchForNewFile(String dirPath) throws IOException, InterruptedException {
        Path dir = Paths.get(dirPath);
        try (WatchService watcher = FileSystems.getDefault().newWatchService()) {
            dir.register(watcher, ENTRY_CREATE);
            System.out.println("Watching directory: " + dir.toAbsolutePath());

            while (true) {
                WatchKey key = watcher.take();  // blocks until an event
                for (WatchEvent<?> ev : key.pollEvents()) {
                    if (ev.kind() == ENTRY_CREATE) {
                        Path created = dir.resolve((Path) ev.context());
                        System.out.println("Detected new file: " + created.getFileName());
                        return created;
                    }
                }
                if (!key.reset()) {
                    throw new IOException("WatchKey no longer valid for " + dir);
                }
            }
        }
    }

    private byte[] readWhenReady(Path path, int maxRetries, long delayMs) throws IOException, InterruptedException {
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                return Files.readAllBytes(path);
            } catch (FileSystemException ex) {
                System.out.printf(
                        "Attempt %d/%d: file still locked, retrying in %dms…%n",
                        attempt, maxRetries, delayMs
                );
                Thread.sleep(delayMs);
            }
        }
        // last attempt (will either succeed or throw)
        return Files.readAllBytes(path);
    }
}
