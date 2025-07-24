package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.net.URISyntaxException;

public class ImageResponseController {
    @FXML
    public VBox imageVbox;

    @FXML
    public Rectangle loadingBar;

    @FXML
    public HBox loadingGif;

    @FXML
    public HBox loadingGroup;

    @FXML
    public Text statusText;

    public AskHandling askHandling;
    void init(AskHandling askHandling) {
        this.askHandling = askHandling;
    }
    public void setPromptedText(String text) throws URISyntaxException {
        loadingBar.setWidth(0);
        ComfyUIClient comfyUIClient = new ComfyUIClient();
        comfyUIClient.init(askHandling);
        comfyUIClient.sendPromptToServer(text, this);
    }
}
