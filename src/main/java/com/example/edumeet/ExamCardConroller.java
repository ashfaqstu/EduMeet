package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

// import java.awt.*; // Remove this import if not needed elsewhere
import javafx.scene.control.Button;
import java.net.URL;
import java.util.ResourceBundle;

import com.example.edumeet.models.ExamScript;
import com.example.edumeet.models.Course;

public class ExamCardConroller implements Initializable {
    @FXML
    private HBox dropBox;
    @FXML
    private Label topicName;
    @FXML
    private Label examCourseCode;
    @FXML
    private Label createdBy;
    @FXML
    private Label scheduledFor;
    @FXML
    private Label examDuration;
    @FXML
    private Button examTakeButton;
    @FXML
    private Button examResultsViewButton;

    private ExamScript examScript;
    private Course course;
    public void init(ExamScript examScript, Course course){
        this.examScript = examScript;
        this.course = course;
        setter();
        
    }
    private void setter(){
        //set the exam data as needed
        topicName.setText(examScript.getTopicName());
        examCourseCode.setText(course.getCourseCode());
        createdBy.setText(examScript.getCreatedBy());
        // Format the scheduledFor date-time nicely
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        scheduledFor.setText(examScript.getScheduledFor().format(formatter));
        examDuration.setText(String.valueOf(examScript.getExamDurationInMinutes()));
        if(examScript.isExamAllowed()){
            examTakeButton.setDisable(false);
        } else {
            examTakeButton.setDisable(true);
        }
        if(examScript.isResultPublished()){
            examResultsViewButton.setDisable(false);
        } else {
            examResultsViewButton.setDisable(true);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }

}
