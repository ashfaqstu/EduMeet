package com.example.edumeet;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ModelController {
    private static final String API_TOKEN = "fa016b16eb27434a9a05df1845c9ebe6";
    private static final String SEARCH_URL = "https://api.sketchfab.com/v3/search?type=models&q=";

    public void initialize(WebView webView,String modelNameField) {
        // JavaFX WebView to display the Sketchfab Viewer

        WebEngine webEngine = webView.getEngine();

        String modelName = modelNameField.trim();
        if (!modelName.isEmpty()) {
            searchAndPreviewModel(modelName, webEngine);
        }

    }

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

                    JSONArray results = responseJson.getJSONArray("results");
                    String modelUid = results.getJSONObject(0).getString("uid");
                    System.out.println("Found model UID: " + modelUid);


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
