package com.example.edumeet;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.web.WebView;
import javafx.scene.web.WebEngine;
import javafx.stage.Stage;

public class ModelViewerJavaFX extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create a WebView to display Google Model Viewer
        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();

        // File path for the GLB model
        String modelPath = "D:/models/model.glb"; // Make sure this path is correct and the model exists

        // Google Model Viewer HTML with file path to GLB model
        String modelViewerHTML =
                "<!DOCTYPE html>" +
                        "<html>" +
                        "<head>" +
                        "<script type=\"module\" src=\"https://cdn.jsdelivr.net/npm/@google/model-viewer@1.9.0/dist/model-viewer.min.js\"></script>" +
                        "</head>" +
                        "<body>" +
                        "<model-viewer src=\"file:///" + modelPath.replace("\\", "/") + "\" alt=\"3D Model\" auto-rotate camera-controls></model-viewer>" +
                        "</body>" +
                        "</html>";

        // Load the model viewer HTML in the WebEngine
        webEngine.loadContent(modelViewerHTML);

        // Create a scene and set up the stage
        Scene scene = new Scene(webView, 800, 600);
        primaryStage.setTitle("3D Model Preview");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
