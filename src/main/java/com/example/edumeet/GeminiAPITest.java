package com.example.edumeet;

import okhttp3.*;

public class GeminiAPITest {

    private static final String BASE_URL = "https://api.gemini.com/v1/pubticker/";

    public static void main(String[] args) {
        // The symbol for the market you want to test (e.g., btcusd, ethusd)
        String symbol = "btcusd";

        // Create an OkHttpClient instance
        OkHttpClient client = new OkHttpClient();

        // Create the request to get market data for the specified symbol
        Request request = new Request.Builder()
                .url(BASE_URL + symbol)
                .build();

        // Execute the request
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                // Print the JSON response to the console
                System.out.println("Response: " + response.body().string());
            } else {
                System.out.println("Request failed with status code: " + response.code());
            }
        } catch (Exception e) {
            System.out.println("Error during the request: " + e.getMessage());
        }
    }
}
