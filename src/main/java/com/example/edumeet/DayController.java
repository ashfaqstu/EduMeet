package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DayController {
    @FXML
    private Label dayText;

    @FXML
    private VBox list;

    public void setDayText(String text) {
        dayText.setText(text);
    }
    public void addEvent(String event) {
        Label eventLabel = new Label(event);
        if(event.contains("Exam")){
            eventLabel.setStyle("-fx-text-fill: #30004d ; -fx-font-style: arial; -fx-font-weight: bold; -fx-background-color: rgba(255,66,239,0.9); -fx-background-radius: 20; -fx-padding: 3 8 3 8; -fx-margin: 2 2 5 2;");

        }
        if(event.contains("Class")){
            eventLabel.setStyle("-fx-text-fill: #4d0035 ; -fx-font-style:arial; -fx-font-weight: bold; -fx-background-color: rgba(255,255,255,0.9); -fx-background-radius: 20; -fx-padding: 3 8 3 8; -fx-margin: 2 2 5 2;");
        }
        list.getChildren().add(eventLabel);
    }


}
