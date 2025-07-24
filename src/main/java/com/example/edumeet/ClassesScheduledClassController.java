package com.example.edumeet;

import java.net.URL;
import java.util.ResourceBundle;

import com.example.edumeet.models.Course;
import com.example.edumeet.models.ScheduledClass;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class ClassesScheduledClassController implements Initializable {
    @FXML
    private HBox dropBox;
    @FXML
    private Label className;
    @FXML
    private Label classCourseCode;
    @FXML
    private Label createdBy;
    @FXML
    private Label scheduledFor;
    
    @FXML
    private Button startClassButton;

    private ScheduledClass scheduledClass;
    private Course course;
    
    public void init(ScheduledClass scheduledClass) {
        // setCommonController(commonController);
        this.scheduledClass = scheduledClass;
        // this.course = course;
        setter();
        
    }
    private ClassesController parentController;
    private CommonController commonController;
    public void setParentController(ClassesController controller) {
        // This method can be used to set the parent controller if needed
        this.parentController = controller;
    }
    private void setter(){
        //set the exam data as needed
        className.setText(scheduledClass.getClassName());
        classCourseCode.setText(scheduledClass.getCourseCode());
        createdBy.setText(scheduledClass.getCreatedBy());
        // Format the scheduledFor date-time nicely
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        scheduledFor.setText(scheduledClass.getScheduledFor().format(formatter));

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }

    @FXML
    public void startClassButtonClicked(ActionEvent event) {
        // Logic to handle the exam taking button click
        try {
            // TODO
            System.out.println("Start class button clicked for class: " + scheduledClass.getClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

}