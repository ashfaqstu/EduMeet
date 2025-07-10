package com.example.edumeet;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

public class GenerateTextFromTextInput {
    public static void main(String[] args) {
        // Get the API key from the environment variable
        String apiKey = System.getenv("GOOGLE_API_KEY");
        System.out.println("API Key: " + apiKey);



        // Initialize the client using the environment variable API key
        Client client = new Client();

        // Call the model to generate content
        GenerateContentResponse response = client.models.generateContent(
                "gemini-2.5-flash",  // The model name
                "how can i learn java",  // The prompt text
                null  // Additional parameters, can be null if not needed
        );

        // Output the generated content
        System.out.println(response.text());
    }
}
