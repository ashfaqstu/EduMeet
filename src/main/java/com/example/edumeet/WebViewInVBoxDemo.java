package com.example.edumeet;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

public class WebViewInVBoxDemo extends Application {

    @Override
    public void start(Stage stage) {
        // --- 1  Create the WebView ---
        WebView web = new WebView();
        web.getEngine().loadContent("<h2>Hello from WebView</h2>");

        // --- 2  Put it in a VBox ---
        VBox root = new VBox();
        root.getChildren().add(web);

        // make the WebView grow and fill extra space
        VBox.setVgrow(web, Priority.ALWAYS);

        // --- 3  Show the window ---
        stage.setScene(new Scene(root, 600, 400));
        stage.setTitle("WebView inside VBox");
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}
