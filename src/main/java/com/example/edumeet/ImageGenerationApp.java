import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.control.Button;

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
                String base64Image = runPythonScript();

                // Decode the base64 image string
                byte[] imageBytes = Base64.getDecoder().decode(base64Image);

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

    private String runPythonScript() throws IOException {
        // ProcessBuilder to run the Python script
        ProcessBuilder processBuilder = new ProcessBuilder("python", "path/to/your/python_script.py");
        processBuilder.redirectErrorStream(true);  // Combine stdout and stderr

        // Run the process
        Process process = processBuilder.start();

        // Capture the output from the Python script
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder output = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            output.append(line);
        }

        // Wait for the process to finish
        try {
            process.waitFor();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Return the base64 image data
        return output.toString();
    }
}
