package com.example;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

public class GenerateTextFromTextInput {
    public static void main(String[] args) {
        // Hardcode the API key directly in the client initialization
        String apiKey = "your_api_key_here";  // Replace with your actual API key

        // Initialize the client with the API key
        Client client = new Client(apiKey);

        try {
            // Call the API to generate content from text input
            GenerateContentResponse response = client.models.generateContent(
                    "gemini-2.5-flash",  // The model to use (adjust based on available models)
                    "Explain how AI works in a few words",  // The prompt text
                    null  // Any additional parameters (can be null if not needed)
            );

            // Print the response text
            System.out.println("Generated Content: " + response.text());
        } catch (Exception e) {
            // Handle any exceptions
            System.out.println("Error: " + e.getMessage());
        }
    }
}
