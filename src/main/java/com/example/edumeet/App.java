package com.example.edumeet;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("common.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            //scene.getStylesheets().add(getClass().getResource("/css/Login.css").toExternalForm());
            primaryStage.setTitle("EduMeet Application");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false); // Disable window resizing
            //primaryStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
            primaryStage.show();
            scene.setOnKeyPressed(event -> {
                if (event.getText().equalsIgnoreCase("q")) {
                    primaryStage.close();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();


        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}