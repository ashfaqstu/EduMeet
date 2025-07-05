package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.shape.Rectangle;

public class CoursesCardController {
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

}
