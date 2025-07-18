package com.example.edumeet;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.scene.web.WebEngine;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class SketchfabModelViewerJavaFX extends Application {

    // Sketchfab API token (replace with your actual token)
    private static final String API_TOKEN = "fa016b16eb27434a9a05df1845c9ebe6"; // Replace with your Sketchfab API Token
    private static final String SEARCH_URL = "https://api.sketchfab.com/v3/search?type=models&q=";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // JavaFX WebView to display the Google Model Viewer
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
        primaryStage.setTitle("Sketchfab GLB Viewer in JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Method to search for a model and preview it using Google Model Viewer
    private void searchAndPreviewModel(String modelName, WebEngine webEngine) {
        new Thread(() -> {
            try {
                // Construct the API search URL with the model name, ensuring it fetches only downloadable models
                String searchUrl = SEARCH_URL + modelName + "&downloadable=true"; // Filter for downloadable models
                HttpURLConnection connection = (HttpURLConnection) new URL(searchUrl).openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Authorization", "Token " + API_TOKEN);
                connection.connect();

                // Check the response code and handle it accordingly
                int responseCode = connection.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    System.out.println("Error: Unable to fetch model search results. Response code: " + responseCode);
                    return;
                }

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

                    // Fetch the download URL for GLB format
                    String downloadUrl = String.format("https://api.sketchfab.com/v3/models/%s/download", modelUid);
                    HttpURLConnection downloadConnection = (HttpURLConnection) new URL(downloadUrl).openConnection();
                    downloadConnection.setRequestMethod("GET");
                    downloadConnection.setRequestProperty("Authorization", "Token " + API_TOKEN);
                    downloadConnection.connect();

                    // Check if the response code is 403 (Forbidden)
                    if (downloadConnection.getResponseCode() == HttpURLConnection.HTTP_FORBIDDEN) {
                        System.out.println("Error: This model is not downloadable or you don't have permission.");
                        return;
                    }

                    // Read the model download response
                    BufferedReader downloadReader = new BufferedReader(new InputStreamReader(downloadConnection.getInputStream()));
                    StringBuilder downloadResponse = new StringBuilder();
                    while ((line = downloadReader.readLine()) != null) {
                        downloadResponse.append(line);
                    }

                    // Parse the download URL from the response
                    JSONObject downloadJson = new JSONObject(downloadResponse.toString());
                    String glbUrl = downloadJson.getJSONObject("glb").getString("url");

                    // Download the GLB model and save it to D:\models\model.glb
                    String glbFilePath = downloadGLBModel(glbUrl);

                    // Debugging: Print the file path
                    System.out.println("GLB File Path: " + glbFilePath);

                    // Load the model using Google Model Viewer
                    String modelViewerHTML =
                            "<!DOCTYPE html>" +
                                    "<html>" +
                                    "<head>" +
                                    "<script type=\"module\" src=\"https://cdn.jsdelivr.net/npm/@google/model-viewer@1.9.0/dist/model-viewer.min.js\"></script>" +
                                    "</head>" +
                                    "<body>" +
                                    "<model-viewer src=\"file:///" + glbFilePath.replace("\\", "/") + "\" alt=\"3D Model\" auto-rotate camera-controls></model-viewer>" +
                                    "</body>" +
                                    "</html>";

                    // Load the HTML for Model Viewer in the WebView
                    Platform.runLater(() -> webEngine.loadContent(modelViewerHTML));

                } else {
                    System.out.println("No downloadable models found or model is not downloadable.");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // Method to download the GLB model and return the local file path
    private String downloadGLBModel(String modelUrl) throws IOException {
        // The model will be downloaded to D:\models\model.glb
        String downloadDirectory = "D:\\models\\";
        File downloadFolder = new File(downloadDirectory);
        if (!downloadFolder.exists()) {
            downloadFolder.mkdirs(); // Create the folder if it doesn't exist
        }

        String glbFilePath = downloadDirectory + "model.glb";
        HttpURLConnection connection = (HttpURLConnection) new URL(modelUrl).openConnection();
        connection.setRequestMethod("GET");
        connection.connect();

        // Download the GLB model
        try (InputStream inputStream = connection.getInputStream();
             FileOutputStream fileOutputStream = new FileOutputStream(glbFilePath)) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fileOutputStream.write(buffer, 0, bytesRead);
            }
        }
        System.out.println("GLB file downloaded at: " + glbFilePath);
        return glbFilePath;
    }
}
