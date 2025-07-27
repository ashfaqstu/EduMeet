package com.example.edumeet.schedule;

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
        list.getChildren().add(eventLabel);
    }

}
