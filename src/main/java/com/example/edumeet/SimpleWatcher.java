package com.example.edumeet;

import java.io.IOException;
import java.nio.file.*;

public class SimpleWatcher {
    /**
     * Watch the given directory for newly created files, and
     * print their names as soon as they appear.
     *
     * @param dirPath the directory to watch
     * @throws IOException          if an I/O error occurs
     * @throws InterruptedException if the watch service is interrupted
     */
    public static void watchDirectory(String dirPath) throws IOException, InterruptedException {
        Path dir = Paths.get(dirPath);
        try (WatchService watcher = FileSystems.getDefault().newWatchService()) {
            // Register for "create" events
            dir.register(watcher, StandardWatchEventKinds.ENTRY_CREATE);

            System.out.println("Watching directory: " + "/image");
            while (true) {
                // wait for key to be signalled
                WatchKey key = watcher.take();

                for (WatchEvent<?> ev : key.pollEvents()) {
                    if (ev.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                        Path createdFile = dir.resolve((Path) ev.context());
                        System.out.println("New file detected: " + createdFile.getFileName());
                    }
                }

                // reset the key — if invalid, exit loop
                if (!key.reset()) {
                    System.out.println("WatchKey no longer valid, stopping watcher.");
                    break;
                }
            }
        }
    }

    public static void main(String[] args) {
        try {
            // <-- change this to the folder you want to monitor -->
            // watchDirectory("D:/Javafx/f/EduMeet/src/main/java/com/example/edumeet/image");
            
            
            
            // Use getClassLoader().getResource() to get the directory path for future-proofing
            // This works if the directory is included in the JAR as a resource
            // Note: WatchService only works with real file system paths, not resources inside JARs
            // So, for watching, the directory must exist on the file system
            // If you want to watch a directory outside the JAR, use an absolute or relative path as below:
            watchDirectory(Paths.get("").toAbsolutePath().resolve("src/main/java/com/example/edumeet/image").toString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
