package com.example.edumeet;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import org.json.JSONObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ImageGenerationApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Set up the button and ImageView
        Button generateButton = new Button("Generate Image");
        ImageView imageView = new ImageView();

        generateButton.setOnAction(e -> {
            try {
                // Run the Python script and capture the image output
               byte[] imageBytes= runPythonScript();

                // Decode the base64 image string
//                byte[] imageBytes = Base64.getDecoder().decode(base64Image);

                // Display the image in JavaFX
                Image image = new Image(new ByteArrayInputStream(imageBytes));
                imageView.setImage(image);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        StackPane root = new StackPane();
        root.getChildren().addAll(generateButton, imageView);

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setTitle("JavaFX Image Generation");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private byte[] runPythonScript() throws IOException {
        // ProcessBuilder to run the Python script
        InputStream inputStream = getClass().getResourceAsStream("/b.json");

        if (inputStream == null) {
            System.out.println("Error: a.json file not found in resources.");

        }

        // Read the content of the JSON file
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder jsonString = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            jsonString.append(line);
        }
        reader.close();

        // Parse the JSON content
        JSONObject promptSend = new JSONObject(jsonString.toString());

        // Log the content for debugging
        System.out.println("Loaded prompt JSON:");
        // System.out.println(a.toString());

        // Modify the "text" field in the "6" section of the JSON
        JSONObject prompt6 = promptSend.getJSONObject("6");  // Access "6" as JSONObject
        JSONObject inputs = prompt6.getJSONObject("inputs");  // Access "inputs" as JSONObject

        inputs.put("text", "digital artwork of a " + "woman");

        JSONObject dataj = new JSONObject();
        dataj.put("prompt", promptSend);
        String req  = dataj.toString();

        String ber=req.substring(0,req.length()-1)+",\"client_id\":\"" + 999 + "\"}";


        ProcessBuilder processBuilder = new ProcessBuilder("python", "D:\\Javafx\\new\\src\\main\\resources\\h.py");
        processBuilder.redirectErrorStream(true);  // Combine stdout and stderr

        // Run the process
        Process process = processBuilder.start();

        OutputStream stdin = process.getOutputStream();
        stdin.write(ber.getBytes());
        stdin.close();

        // Capture the output from the Python script
        InputStream stdout = process.getInputStream();
        byte[] imageData = stdout.readAllBytes();

        // Wait for the process to finish
        try {
            process.waitFor();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Return the base64 image data
        return  imageData;

    }
}
