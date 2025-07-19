package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class AskImageGeneration {
    @FXML
    private TextField promptTextField;
    @FXML
    private ImageView image;
// Returns the latest file name in the specified folder, or null if none found
//public static String findLatestFileNameInFolder() {
//    String resourcePath = "/gen";
//    try {
//        // Get the URL to the resource directory
//        URL dirURL = ImageGeneration.class.getResource(resourcePath);
//
//        if (dirURL != null && dirURL.getProtocol().equals("file")) {
//            // Running from filesystem (development environment)
//            File folder = new File(dirURL.toURI());
//            File[] files = folder.listFiles(File::isFile);
//
//            if (files == null || files.length == 0) {
//                return null;
//            }
//
//            File latestFile = files[0];
//            for (File file : files) {
//                if (file.lastModified() > latestFile.lastModified()) {
//                    latestFile = file;
//                }
//            }
//
//            return latestFile.getName();
//        } else {
//            System.out.println("Resource directory not accessible as file: " + resourcePath);
//            return null;
//        }
//    } catch (Exception e) {
//        e.printStackTrace();
//        return null;
//    }
//}

    public void onGenerateButtonClick() throws IOException {
        String prompt = promptTextField.getText().trim();
        if (prompt.isEmpty()) {
            System.out.println("Prompt text cannot be empty.");
            return;
        }
        mt thread = new mt(this);

        generateImage(prompt);
        thread.start(); // Start the thread to watch for new images
        // kick off your generation (which writes into /gen/)

        // — nothing more to do here: when the file actually appears,
        //   watchLoop() will pick it up and update the ImageView.
    }
    public void imageload(ByteArrayInputStream bais) throws IOException {
        // This method is called to load the latest image from the /gen/ folder
        //String latestFileName = findLatestFileNameInFolder();


        // 3. Create a JavaFX Image from that stream
        Image fxImage = new Image(bais);
        image.setImage(fxImage);

//        int num = Integer.parseInt(latestFileName.substring(2, 7));
//            String nextFileName = String.format("s_%05d.png", num + 1);
//            latestFileName = nextFileName;

//        if (latestFileName != null) {
//            // Construct the file path to the latest image
//            Image imageToLoad =new Image(getClass().getResourceAsStream("/gen/" + latestFileName));
//            System.out.println(latestFileName);
//            image.setImage(imageToLoad);
//        } else {
//            System.out.println("No images found in the /gen/ folder.");
//        }

    }



    private static final String API_URL = "http://127.0.0.1:8188/api/prompt";  // Adjust if necessary

    // Method to send the POST request to the API
    private static void startQueue(JSONObject promptWorkflow) {
        try {
            // Setup HTTP connection
            URL url = new URL(API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");

            JSONObject dataj = new JSONObject();

            dataj.put("prompt", promptWorkflow);

            String req  = dataj.toString();

            // Write the req string to the request body
            try (OutputStream os = connection.getOutputStream()) {
                os.write(req.getBytes("UTF-8"));
                os.flush();
                // Get the response from the server
                try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                    String inputLine;
                    StringBuilder response = new StringBuilder();
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    // Log the server's response
                    System.out.println("Response from server: " + response.toString());
                }
            } finally {
                // Ensure the connection is closed
                connection.disconnect();
            }


            // // Convert the JSON object to byte array
            // byte[] data = promptWorkflow.toString().getBytes("UTF-8");

            // // Write the data to the request body
            // try (OutputStream os = connection.getOutputStream()) {
            //     os.write(data);
            //     os.flush();
            // }

            // Get the response code (for debugging)
            // int responseCode = connection.getResponseCode();
            // System.out.println("Response Code: " + responseCode);

            // // Handle the response (for debugging)
            // if (responseCode == HttpURLConnection.HTTP_OK) {
            //     // Get the input stream of the response
            //     try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
            //         String inputLine;
            //         StringBuilder response = new StringBuilder();
            //         while ((inputLine = in.readLine()) != null) {
            //             response.append(inputLine);
            //         }
            //         // Log the server's response
            //         System.out.println("Response from server: " + response.toString());
            //     }
            // } else {
            //     System.out.println("Error: " + responseCode);
            // }

        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    // Method to read a.json, modify it and send the updated JSON as a request
    private static void generateImage(String promptText) {
        try {
            // Read the JSON file from resources
            InputStream inputStream = AskImageGeneration.class.getResourceAsStream("/a.json");

            if (inputStream == null) {
                System.out.println("Error: a.json file not found in resources.");
                return;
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
            JSONObject prompt = new JSONObject(jsonString.toString());

            // Log the content for debugging
            System.out.println("Loaded prompt JSON:");
            System.out.println(prompt.toString());

            // Modify the "text" field in the "6" section of the JSON
            JSONObject prompt6 = prompt.getJSONObject("6");  // Access "6" as JSONObject
            JSONObject inputs = prompt6.getJSONObject("inputs");  // Access "inputs" as JSONObject
            inputs.put("text", "digital artwork of a " + promptText);

            // Log the updated prompt
            System.out.println("Sending the following prompt to the server:");
            System.out.println(prompt.toString());

            // Send the modified prompt to the server
            startQueue(prompt);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    public static void main(String[] args) {
//        String promptText;
//
//        // Check if command line argument is provided
//        if (args.length > 0) {
//            promptText = args[0];  // Use the first argument as the prompt text
//        } else {
//            // If no argument is passed, ask the user for input
//            System.out.print("Enter a prompt text: ");
//            try {
//                BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
//                promptText = reader.readLine();
//            } catch (IOException e) {
//                System.out.println("Error reading input.");
//                return;
//            }
//        }
//
//        // Generate the image with the modified prompt
//        generateImage(promptText);
//        System.out.println("Image generation request sent.");
//    }
}
