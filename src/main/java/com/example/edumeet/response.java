package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class response {


    @FXML
    private Text responseText;
    public void setPromptedText(String text) {
        responseText.setText(text);

    }
}
