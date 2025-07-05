package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.Stack;

public class coursesController implements Initializable {

    @FXML
    private FlowPane coursesContainer;  // Ensure this is injected properly

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Create a Course object for each iteration or dynamically set it
        Course a = new Course("CSE 106", "Sessional", "FEB");

        try {
            // Loop to create multiple course cards
            for (int i = 0; i < 10; i++) {
                // Instantiate a new FXMLLoader for each card
                FXMLLoader coursesLoader = new FXMLLoader(getClass().getResource("coursesCard.fxml"));
                StackPane node = coursesLoader.load();  // Load the course card

                // Get the controller for the course card
                CoursesCardController controller = coursesLoader.getController();

                // Set the data for the course card (different data can be passed per iteration)
                controller.setter(a.getCourseName(), a.getCourseCode(), a.getMonth(), i*10);

                // Add the loaded course card to the FlowPane
                coursesContainer.getChildren().add(node);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error loading course cards", e);
        }
    }
}
