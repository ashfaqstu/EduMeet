package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.net.URL;
import java.util.ResourceBundle;

public class CoursesCardController implements Initializable {
    @FXML
    private Label courseCode;
    @FXML
    private Label courseName;
    @FXML
    private Label month;
    @FXML
    private Rectangle progressBar;


    public void setter(String courseName, String courseCode, String month, double progress) {
        this.courseName.setText(courseName);
        this.courseCode.setText(courseCode);
        this.month.setText(month);
        this.progressBar.setWidth(347*progress /100);
    }
    @FXML
    public VBox courseCard;
    @FXML
    public VBox cardHover;
    @FXML
    public void cardHoverEnter(MouseEvent event) {

        cardHover.setVisible(true);
    }
    @FXML
    public void cardHoverExit(MouseEvent event) {
        cardHover.setVisible(false);
    }
    @FXML
    public ImageView gifImageView;
    @FXML
    public void lessonButtonClicked(MouseEvent event) {
        // Handle lessons button click
        System.out.println("Lessons button clicked for " + courseName.getText());
    }
    @FXML
    public void examsButtonClicked(MouseEvent event) {
        // Handle exams button click
        System.out.println("Exams button clicked for " + courseName.getText());
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {

        Image gifImage = new Image("D:/Javafx/f/EduMeet/src/main/resources/images/exam.gif");

        gifImageView.setImage(gifImage);
        cardHover.setVisible(false);
    }
}
