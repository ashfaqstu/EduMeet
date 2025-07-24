package com.example.edumeet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class App extends Application {
    public static Map<String, List<Thread>> allThreads = new ConcurrentHashMap<>();

    static public double xOffset = 0;
    static public double yOffset = 0;
    static Stage primaryStages;

    static public Stage getPrimaryStage() {
        return primaryStages;
    }

    @Override
    public void stop() {
        // Save all threads to the cache before exiting
        allThreads.forEach((key, value) -> {
            value.forEach(thread -> {
                // Here you can implement the logic to save each thread
                // For example, you might want to save their state or any other relevant information
                System.out.println("closing thread: " + thread.getName());
                thread.interrupt(); // Interrupt the thread if needed
            });
        });
        System.out.println("Application is closing. All threads saved.");
    }

    @Override
    public void start(Stage primaryStage) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutdown hook running...");
            stop(); // or call your cleanup logic here
        }));
        
        if(!App.allThreads.containsKey("PING")) {
            App.allThreads.put("PING", new ArrayList<>());
        }
        if(!App.allThreads.containsKey("VIDEO")) {
            App.allThreads.put("VIDEO", new ArrayList<>());
        }
        if(!App.allThreads.containsKey("AUDIO")) {
            App.allThreads.put("AUDIO", new ArrayList<>());
        }
        if(!App.allThreads.containsKey("SCREEN")) {
            App.allThreads.put("SCREEN", new ArrayList<>());
        }

        primaryStages = primaryStage;
        try {

            // FXMLLoader loader = new FXMLLoader(getClass().getResource("common.fxml"));
    //            FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
//            Parent root = loader.load();
//            Scene scene = new Scene(root);
//            // scene.getStylesheets().add(getClass().getResource("/css/Login.css").toExternalForm());
            primaryStage.setTitle("EduMeet Application");
            primaryStage.centerOnScreen();
            primaryStage.setResizable(false); // Disable window resizing
            primaryStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
//            Rectangle clip = new Rectangle(0, 0, 1144, 940);
//            clip.setArcWidth(40);  // Radius of 20 for rounded corners
//            clip.setArcHeight(40); // Radius of 20 for rounded corners
//            scene.setClip(clip);  // Set the canvas clip
            Router.routToCommon();
            // FXMLLoader loader = new FXMLLoader(getClass().getResource("common.fxml"));
            // // FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
            // Parent root = loader.load();
            // Scene scene = new Scene(root);
            // // scene.g(scene);
            // primaryStage.setResizable(false); // Disable window resizing
            // primaryStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
            // primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}