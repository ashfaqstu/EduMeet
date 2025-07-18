package com.example.edumeet;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class working3d extends Application {

    // Sketchfab API token (replace with your actual token)
    private static final String API_TOKEN = "fa016b16eb27434a9a05df1845c9ebe6"; // Replace with your Sketchfab API Token
    private static final String SEARCH_URL = "https://api.sketchfab.com/v3/search?type=models&q=";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // JavaFX WebView to display the Sketchfab Viewer
        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();

        // Create a text field for model name search
        TextField modelNameField = new TextField();
        modelNameField.setPromptText("Enter model name");

        // Create a button to search and load the model
        Button searchButton = new Button("Search and Preview Model");

        // Add an event handler to search for the model when the button is clicked
        searchButton.setOnAction(event -> {
            String modelName = modelNameField.getText().trim();
            if (!modelName.isEmpty()) {
                searchAndPreviewModel(modelName, webEngine);
            }
        });

        // Use VBox layout for stacking UI components vertically
        VBox vbox = new VBox(10, modelNameField, searchButton, webView);
        vbox.setStyle("-fx-padding: 20; -fx-alignment: center;");

        // Set up the scene and stage
        Scene scene = new Scene(vbox, 800, 600);
        primaryStage.setTitle("Sketchfab Viewer in JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Method to search for a model and preview it
    private void searchAndPreviewModel(String modelName, WebEngine webEngine) {
        new Thread(() -> {
            try {
                // Construct the API search URL with the model name
                String searchUrl = SEARCH_URL + modelName;
                HttpURLConnection connection = (HttpURLConnection) new URL(searchUrl).openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Authorization", "Token " + API_TOKEN);
                connection.connect();

                // Read the response from the Sketchfab API
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String line;
                StringBuilder response = new StringBuilder();
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                // Parse the response JSON
                JSONObject responseJson = new JSONObject(response.toString());
                if (responseJson.has("results") && responseJson.getJSONArray("results").length() > 0) {
                    // Get the UID of the first model in the search results
                    JSONArray results = responseJson.getJSONArray("results");
                    String modelUid = results.getJSONObject(0).getString("uid");
                    System.out.println("Found model UID: " + modelUid);

                    // Generate the viewer URL with the model UID
                    String sketchfabViewerHTML =
                            "<!DOCTYPE HTML>" +
                                    "<html>" +
                                    "<head>" +
                                    "<script type=\"text/javascript\" src=\"https://static.sketchfab.com/api/sketchfab-viewer-1.12.1.js\"></script>" +
                                    "</head>" +
                                    "<body>" +
                                    "<iframe src=\"\" id=\"api-frame\" allow=\"autoplay; fullscreen; xr-spatial-tracking\" " +
                                    "xr-spatial-tracking execution-while-out-of-viewport execution-while-not-rendered web-share " +
                                    "allowfullscreen mozallowfullscreen=\"true\" webkitallowfullscreen=\"true\"></iframe>" +
                                    "<script type=\"text/javascript\">" +
                                    "var iframe = document.getElementById('api-frame');" +
                                    "var modelUID = '" + modelUid + "';" +
                                    "var client = new Sketchfab(iframe);" +
                                    "client.init(modelUID, {" +
                                    "   success: function(api) {" +
                                    "       api.start();" +
                                    "       api.addEventListener('viewerready', function() {" +
                                    "           console.log('Viewer is ready');" +
                                    "       });" +
                                    "   }," +
                                    "   error: function() {" +
                                    "       console.log('Viewer initialization failed');" +
                                    "   }" +
                                    "});" +
                                    "</script>" +
                                    "</body>" +
                                    "</html>";

                    // Load the viewer HTML in the WebEngine (WebView) on the FX application thread
                    Platform.runLater(() -> webEngine.loadContent(sketchfabViewerHTML));

                } else {
                    System.out.println("No models found");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
