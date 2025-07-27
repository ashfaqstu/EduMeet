package com.example.edumeet;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import org.bytedeco.opencv.presets.opencv_core;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;

import javax.imageio.ImageIO;
import javafx.scene.shape.Rectangle;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.UUID;
import java.nio.charset.StandardCharsets;

public class ComfyUIClient{

    private static final String SERVER_ADDRESS = "127.0.0.1:8188";
    private static final String CLIENT_ID = UUID.randomUUID().toString();
    private WebSocketClient client;
    AskHandling askHandling;
    public void init(AskHandling askHandling) {
        this.askHandling = askHandling;
    }

//    private TextField promptField;
//    private ImageView imageView;
//
//
//
//    @Override
//    public void start(Stage primaryStage) {
//        // UI Components
//        promptField = new TextField();
//        promptField.setPromptText("Enter prompt for image generation");
//
//        Button sendButton = new Button("Generate Image");
//        sendButton.setOnAction(event -> {
//            try {
//                sendPromptToServer(promptField.getText());
//            } catch (URISyntaxException e) {
//                throw new RuntimeException(e);
//            }
//        });
//
//        imageView = new ImageView();
//        imageView.setFitWidth(512);
//        imageView.setFitHeight(512);
//
//        VBox layout = new VBox(10, promptField, sendButton, imageView);
//        Scene scene = new Scene(layout, 600, 600);
//
//        primaryStage.setTitle("ComfyUI Front End");
//        primaryStage.setScene(scene);
//        primaryStage.show();
//    }



    public void sendPromptToServer(String prompt,ImageResponseController controller) throws URISyntaxException {
        // Send prompt to the server and wait for response
        String promptId = queuePrompt(prompt);

        // Connect to WebSocket server to receive generated image
        connectToWebSocket(promptId,controller);
    }

    private String queuePrompt(String prompt) {
        // Send prompt to server using HTTP POST and get prompt ID
        try {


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
            inputs.put("text", "" + prompt);
//
//


            URL url = new URL("http://" + SERVER_ADDRESS + "/prompt");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            JSONObject dataj = new JSONObject();
            dataj.put("prompt", promptSend);
            String req  = dataj.toString();

            String ber=req.substring(0,req.length()-1)+",\"client_id\":\"" + CLIENT_ID + "\"}";
//            System.out.println(ber);
//            System.out.println( req);
            String response="";
            try (OutputStream os = connection.getOutputStream()) {
                os.write(ber.getBytes("UTF-8"));
                os.flush();
                // Get the response from the server
                try  {

                    connection.connect();
                    response =""+ new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

                    System.out.println("Response from server: " + response);
                }
                catch (IOException e) {
                    System.out.println("Error reading response from server: " + e.getMessage());
                }
            } finally {
                // Ensure the connection is closed
                connection.disconnect();
            }

//            String jsonData = "{\"prompt\":\"" + prompt + "\",\"client_id\":\"" + CLIENT_ID + "\"}";
//            byte[] outputBytes = jsonData.getBytes(StandardCharsets.UTF_8);
//            connection.getOutputStream().write(outputBytes);
//
//            // Read response from server and get the prompt ID
//            connection.connect();
//            String response = new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            // For simplicity, let's assume the response contains the prompt ID
            // You should properly parse the response to extract the prompt ID
            return response; // Replace with actual parsing of the response
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public void closeConnections() {
        if (client != null && client.isOpen()) {
            client.close();
            System.out.println("WebSocket connection closed by client.");
        } else {
            System.out.println("WebSocket is not open or already closed.");
        }
    }
    private void connectToWebSocket(String responseReceived,ImageResponseController controller ) throws URISyntaxException {
        //System.out.println("promptId = " + promptId);


        JSONObject jsonObject = new JSONObject(responseReceived);
        String promptId = jsonObject.getString("prompt_id");

        //System.out.println("Prompt ID: " + promptId);

        String wsUri = "ws://" + SERVER_ADDRESS + "/ws?clientId=" + CLIENT_ID;



        //System.out.println("Connecting to websocket at: " + wsUri);



        client = new WebSocketClient(new URI(wsUri)) {
            @Override
            public void onOpen(ServerHandshake handshakedata) {
                System.out.println("WebSocket connection opened");
            }
            public void onMessage(ByteBuffer message) {
                // Check the size of the message received
                int messageSize = message.remaining();
                System.out.println("Received message of size: " + messageSize + " bytes");

                if (messageSize <= 8) {
                    System.err.println("Received message is too small to contain valid image data.");
                    return;
                }


                byte[] imageBytes = new byte[messageSize - 8];
                message.position(8);
                message.get(imageBytes);

                try {
                    // Decode the byte array into an image
                    BufferedImage image = decodeBytesToImage(imageBytes);
                    if (image != null) {
                        try {
                            Platform.runLater(() -> {
                                try {
                                    Image im=new Image(new ByteArrayInputStream(imageBytes));
                                    ImageView imageView= new ImageView(im);
                                    imageView.setPreserveRatio(true);
                                    imageView.setFitHeight(300);
                                    Rectangle rect = new Rectangle(im.getWidth(), 300);
                                    rect.setArcWidth(40);
                                    rect.setArcHeight(40);
                                    imageView.setClip(rect);
                                    controller.imageVbox.getChildren().add(imageView);
                                    controller.loadingGroup.setVisible(false);
                                    controller.loadingGroup.setManaged(false);
                                    controller.statusText.setText("Image generated successfully.");
                                    controller.loadingGif.setVisible(false);
                                    controller.loadingGif.setManaged(false);
                                    askHandling.disable();
                                    System.out.println("Image received and decoded successfully.");
                                    closeConnections();

                                } catch (Exception e) {
                                    throw new RuntimeException(e);
                                }
                            });
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }


                    } else {
                        System.err.println("Failed to decode image.");
                    }

                    // Now, you can display the image or process it further.
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            private BufferedImage decodeBytesToImage(byte[] imageData) throws IOException {
                if (imageData == null || imageData.length == 0) {
                    System.err.println("Received empty image data.");
                    return null;
                }

                ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageData);
                BufferedImage image = ImageIO.read(byteArrayInputStream); // This will decode the image

                if (image == null) {
                    System.err.println("Failed to decode image with ImageIO.");
                }

                return image;
            }

            @Override
            public void onMessage(String message) {
                System.out.println("Message received: " + message);
                if(message.contains("value")) {
                    JSONObject jsonObject = new JSONObject(message);
                    JSONObject dataObject = jsonObject.getJSONObject("data");
                    int value = dataObject.getInt("value");
                    controller.loadingBar.setWidth((double) (368 * value) /20);
                }





                //System.out.println("Received message Byte: " + a);
                // Listen for WebSocket messages to retrieve the image
//                if (message.contains("queue_remaining")) {
//                    System.out.println("Queue remaining");
//                    // Process the image data (this is a simplified version)
//                    byte[] imageData = extractImageDataFromMessage(message);
//                    System.out.println(imageData);
//                    Image image = new Image(new ByteArrayInputStream(imageData));
//                    // Save the image to a local file
//                    try (OutputStream out = new FileOutputStream("C:\\Users\\user\\Desktop\\codes\\generated_image.png")) {
//                        out.write(imageData);
//                    } catch (FileNotFoundException e) {
//                        throw new RuntimeException(e);
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }
//                    imageView.setImage(image);
//                    imageView.setImage(image);
//
//                }

            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                System.out.println("WebSocket connection closed");
            }

            @Override
            public void onError(Exception ex) {
                ex.printStackTrace();
            }
        };

        // Connect to WebSocket server
        client.connect();
    }

    private byte[] extractImageDataFromMessage(String message) {
        // Extract image data from WebSocket message (this is a simplified version)
        // In a real scenario, you will need to decode the image data properly
        return message.getBytes(StandardCharsets.UTF_8); // Replace with actual image data extraction logic
    }
}
