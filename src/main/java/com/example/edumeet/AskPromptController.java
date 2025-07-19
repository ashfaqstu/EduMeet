package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.scene.text.Text;

public class prompt {
    @FXML
    private Text promptedText;
    public void setPromptedText(String text) {
        promptedText.setText(text);
    }


}
