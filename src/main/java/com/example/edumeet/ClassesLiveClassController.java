package com.example.edumeet;

import javafx.scene.shape.Rectangle;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.stage.StageStyle;
import org.lwjgl.system.CallbackI.S;

import com.example.edumeet.conference.StudentUIController;
import com.example.edumeet.models.Course;
import com.example.edumeet.models.LiveClass;
import com.example.edumeet.models.ScheduledClass;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


public class ClassesLiveClassController implements Initializable {
    
    @FXML
    private Label className;
    @FXML
    private Label classCourseCode;
    @FXML
    private Label createdBy;
    @FXML
    private Label scheduledFor;
    
    
    private LiveClass liveClass;
    private ScheduledClass scheduledClass;
    private Course course;
    
    public void init(LiveClass liveClass) {
        // setCommonController(commonController);
        this.liveClass = liveClass;
        this.scheduledClass = liveClass.getScheduledClass();
        // this.course = course;
        setter();
        
    }
    private ClassesController parentController;
    private CommonController commonController;
    public void setParentController(ClassesController controller) {
        // This method can be used to set the parent controller if needed
        this.parentController = controller;
    }
    public void setCommonController(CommonController commonController) {
        this.commonController = commonController;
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

    @FXML
    public void joinClassButtonClicked(ActionEvent event) {
        // Logic to handle the exam taking button click
        System.out.println("Join class button clicked for class: " + scheduledClass.getClassName());
        
        try {
			ServerHandler.joinClass(SessionTracker.getSessionId(), liveClass);
            Stage stage = new Stage();
            stage.setTitle("Students's Classroom");
            stage.setResizable(false);
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("classRoomStudent.fxml"));

            Parent root = fxmlLoader.load();
            Rectangle rectangle = new Rectangle(941,600);
            rectangle.setArcHeight(40);
            rectangle.setArcWidth(40);
            root.setClip(rectangle);

            Scene scene = new Scene(root);
            StudentUIController controller= fxmlLoader.getController();
            controller.init(liveClass,stage);

            stage.setOnCloseRequest((mevent) -> {
                controller.leaveAction();
            });
            scene.setFill(null);
            stage.initStyle(StageStyle.UNDECORATED);
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.setScene(scene);
            stage.show();
		} catch (UnauthorizedAccessException e) {
            Router.routToLogin();
			e.printStackTrace();
		} catch (RuntimeException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (CouldNotConnectToServer e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}


    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }

    
    

}