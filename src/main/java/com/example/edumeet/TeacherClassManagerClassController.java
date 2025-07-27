package com.example.edumeet;


import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
// import java.awt.*; // Remove this import if not needed elsewhere
import javafx.scene.control.Button;
import javafx.fxml.FXMLLoader;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.stage.StageStyle;
import org.lwjgl.system.CallbackI.F;

import com.example.edumeet.models.ExamScript;
import com.example.edumeet.models.LiveClass;
import com.example.edumeet.models.ScheduledClass;
import com.almasb.fxgl.entity.action.Action;
import com.example.edumeet.conference.TeacherUIController;
import com.example.edumeet.models.Course;

public class TeacherClassManagerClassController implements Initializable {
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
    private TeacherClassManagerController parentController;
    private CommonController commonController;
    public void setParentController(TeacherClassManagerController controller) {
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
    public void startClassButtonClicked(ActionEvent mouseEvent) {
        // Logic to handle the exam taking button click
        ClassroomConferenceServer classroomConferenceServer = null;
        try {
            // TODO
            System.out.println("Start class button clicked for class: " + scheduledClass.getClassName());
            // ClassroomConferenceServer.main(null);
            if(ClassroomConferenceServer.isServerOn()){
                System.out.println("Server is already running.");
                return;
            }
            classroomConferenceServer = new ClassroomConferenceServer();

            while(classroomConferenceServer.getPortsAssigned()<3){
                try {
                    Thread.sleep(50); // Wait for 50 milliseconds before checking again
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            
            LiveClass liveclass = ServerHandler.startClass(SessionTracker.getSessionId(), scheduledClass, ClassroomConferenceServer.getTeacherIp(), classroomConferenceServer.getVideoPort(), classroomConferenceServer.getAudioPort(), classroomConferenceServer.getScreenPort());
            
            
            
            Stage stage = new Stage();
            stage.setTitle("Teacher's Classroom");
            stage.setResizable(false);
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("classRoomTeacher.fxml"));
            Parent root = fxmlLoader.load();
            Scene scene = new Scene(root);
            
            TeacherUIController controller= fxmlLoader.getController();
            controller.setLiveClass(liveclass);
            controller.setStage(stage);
            controller.init(classroomConferenceServer);
            Rectangle rectangle = new Rectangle(940,584);
            rectangle.setArcHeight(40);
            rectangle.setArcWidth(40);
            root.setClip(rectangle);
            stage.initStyle(StageStyle.UNDECORATED);
            stage.initStyle(StageStyle.TRANSPARENT);
            scene.setFill(null);
            stage.setOnCloseRequest((event) -> {
                controller.leaveAction();
            });
            stage.setScene(scene);
            stage.show();


        } catch (Exception e) {
            if(classroomConferenceServer != null) {
                classroomConferenceServer.closeThreads();
            }
        }
    }
    

}
