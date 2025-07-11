package com.example.edumeet;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

// import io.github.cdimascio.dotenv.Dotenv;
import javafx.application.Platform;

import java.io.IOException;


class GenerateTextFromTextInput extends Thread {
    private askHandling listener;
    private String input;
    public GenerateTextFromTextInput(askHandling listener,String input) {
        this.listener = listener;
        this.input = input;
    }
    public void run() {
        // Get the API key from the environment variable
        // Dotenv  dotenv = Dotenv.load();
        // String apiKey = dotenv.get("GOOGLE_API_KEY");
        String apiKey = System.getenv("GOOGLE_API_KEY");


        // Initialize the client using the environment variable API key
        Client client = Client.builder().apiKey(apiKey).build();

        // Call the model to generate content
        GenerateContentResponse response = client.models.generateContent(
                "gemini-2.5-flash",  // The model name
                input,  // The prompt text
                null  // Additional parameters, can be null if not needed
        );

        // Output the generated content

        try {
            Platform.runLater(() -> {
                try {
                    System.out.println(response.text());
                    listener.responseBoxInsert(response.text());
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
