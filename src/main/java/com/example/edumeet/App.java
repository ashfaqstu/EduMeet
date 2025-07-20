package com.example.edumeet;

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

    static public double xOffset = 0;
    static public double yOffset = 0;
    static Stage primaryStages;

    static public Stage getPrimaryStage() {
        return primaryStages;
    }

    @Override
    public void start(Stage primaryStage) {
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