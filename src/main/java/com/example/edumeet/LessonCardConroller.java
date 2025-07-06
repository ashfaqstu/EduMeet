package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.ResourceBundle;

public class LessonCardConroller implements Initializable {
    @FXML
    private HBox dropBox;
    @FXML
    private void dropDownClicked(MouseEvent event) {
        dropBox.setVisible(!dropBox.isVisible());
        dropBox.setManaged(!dropBox.isManaged());
        System.out.println("clicked");
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dropBox.setVisible(false);
        dropBox.setManaged(false);
    }
}
