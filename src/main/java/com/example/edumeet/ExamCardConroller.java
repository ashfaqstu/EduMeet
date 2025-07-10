package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import java.awt.*;
import java.net.URL;
import java.util.ResourceBundle;

public class ExamCardConroller implements Initializable {
    @FXML
    private HBox dropBox;
    @FXML
    private Label topic;
    @FXML
    private void dropDownClicked(MouseEvent event) {
        System.out.println("exam clicked");
    }
    private Exam exam;
    public void init(Exam exam){
        this.exam = exam;
    }
    private void setter(){
        //set the exam data as needed
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }
}
