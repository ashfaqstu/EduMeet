package com.example.edumeet;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class test extends Application {





    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox();
        WebView webView = new WebView();
        webView.setPrefSize(800, 600);
        ModelController modelController = new ModelController();
        modelController.initialize(webView, "robot");
        root.getChildren().add(webView);
        Scene scene = new Scene(root);

        primaryStage.setTitle("Sketchfab Viewer in JavaFX");
        primaryStage.setScene(scene);
        //primaryStage.initStyle(StageStyle.UNDECORATED); // Optional: Remove window decorations
        primaryStage.show();



    }

    public static void main(String[] args) {
        launch(args);
    }
}