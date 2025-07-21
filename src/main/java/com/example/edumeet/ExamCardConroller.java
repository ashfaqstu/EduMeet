package com.example.edumeet;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
// import java.awt.*; // Remove this import if not needed elsewhere
import javafx.scene.control.Button;
import javafx.fxml.FXMLLoader;
import java.net.URL;
import java.util.ResourceBundle;

import org.lwjgl.system.CallbackI.F;

import com.example.edumeet.models.ExamScript;
import com.almasb.fxgl.entity.action.Action;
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
    public void init(ExamScript examScript, Course course, CommonController commonController) {
        setCommonController(commonController);
        this.examScript = examScript;
        this.course = course;
        setter();
        
    }
    private ExamsController parentController;
    private CommonController commonController;
    public void setParentController(ExamsController controller) {
        // This method can be used to set the parent controller if needed
        this.parentController = controller;
    }
    public void setCommonController(CommonController commonController) {
        // This method can be used to set the common controller if needed
        this.commonController = commonController;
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

    @FXML
    public void examTakeButtonClicked(ActionEvent event) {
        // Logic to handle the exam taking button click
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("examTakingPage.fxml"));
            VBox root = loader.load(); // or whatever the root node is
            ExamTakingPageController controller = loader.getController();
            controller.init(examScript, course, commonController);
            commonController.getLayout().setCenter(root); 
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void examResultsViewButtonClicked(ActionEvent event) {
        // Logic to handle the exam results view button click
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("examResultsViewPage.fxml"));
            VBox root = loader.load(); // or whatever the root node is
            ExamResultsViewPageController controller = loader.getController();
            controller.init(examScript, course, commonController);
            commonController.getLayout().setCenter(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
