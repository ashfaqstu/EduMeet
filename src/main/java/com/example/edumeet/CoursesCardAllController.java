package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import com.example.edumeet.models.*;

public class CoursesCardAllController extends coursesController implements Initializable {
    @FXML
    private Label courseCode;
    @FXML
    private Label courseName;
    @FXML
    private Label month;
    @FXML
    private Label year;
    

    private Course course;
    private CoursesEventHandler listener;

    public void init(Course course, double progress, CoursesEventHandler listener) {
        this.listener = listener;
        setCourse(course);
    }

    public void setCourse(Course course) {
        this.course = course;
        System.out.println(course == null ? "Course is null" : "Course is set");
        this.courseName.setText(course.getCourseName());
        this.courseCode.setText(course.getCourseCode());
        this.month.setText(course.getCourseMonth());
        this.year.setText(course.getCourseYear());
    }

    //card ui
    @FXML
    public VBox courseCard;
    

    //Button Handling
    @FXML
    public void initialize(URL location, ResourceBundle resources) {
        initializeButtonAnimations();
        // Image gifImage = new Image("D:\\Javafx\\f\\EduMeet\\src\\main\\resources\\images\\exam.gif");
        // Image gifImage = new Image("D:\\UserRagib\\Works\\Programming\\CSE108\\javafx_project\\project\\Online_edu_platform\\edumeetClient\\EduMeet\\src\\main\\resources\\images\\exam.gif");
    }
    @FXML
    private Button enrollButton, cancelButton;

    // Add animation to buttons after initialization
    @FXML
    private void initializeButtonAnimations() {
        addButtonHoverAnimation(enrollButton);
        addButtonHoverAnimation(cancelButton);
    }

    private void addButtonHoverAnimation(Button button) {
        button.setOnMouseEntered(e -> {
            button.setRotate(6);

        });
        button.setOnMouseExited(e -> {
            button.setRotate(0);
        });
    }
    
    @FXML
    public void enrollButtonClicked(MouseEvent event) {
        try {
            ServerHandler.sendEnrollRequest(SessionTracker.getSessionId(), course.getCourseId());
        } catch (RuntimeException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (UnauthorizedAccessException e) {
            Router.routToLogin();
            e.printStackTrace();
        }
            
    }
    @FXML
    public void unenrollButtonClicked(MouseEvent event){
        try {
            ServerHandler.sendUnenrollRequest(SessionTracker.getSessionId(), course.getCourseId());
        } catch (RuntimeException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (UnauthorizedAccessException e) {
            Router.routToLogin();
            e.printStackTrace();
        }
    }




}
