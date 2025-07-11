package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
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

public class CoursesCardController extends coursesController implements Initializable {
    @FXML
    private Label courseCode;
    @FXML
    private Label courseName;
    @FXML
    private Label month;
    @FXML
    private Label year;
    @FXML
    private Rectangle progressBar;

    private Course course;
    private CoursesEventHandler listener;

    public void init(Course course, double progress, CoursesEventHandler listener) {
        this.progressBar.setWidth(347*progress);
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

    //Button Handling
    @FXML
    public ImageView gifImageView;
    @FXML
    public void lessonButtonClicked(MouseEvent event) throws IOException {
        if (listener != null) {
            listener.onLessonSelected(course);
        }
    }
    @FXML
    public void examsButtonClicked(MouseEvent event) throws IOException {
        if (listener != null) {
            listener.onExamSelected(course);
        }
    }



    @Override
    public void initialize(URL location, ResourceBundle resources) {

        // Image gifImage = new Image("D:\\Javafx\\f\\EduMeet\\src\\main\\resources\\images\\exam.gif");
        // Image gifImage = new Image("D:\\UserRagib\\Works\\Programming\\CSE108\\javafx_project\\project\\Online_edu_platform\\edumeetClient\\EduMeet\\src\\main\\resources\\images\\exam.gif");
        Image gifImage = new Image(getClass().getResource("/images/exam.gif").toExternalForm());

        gifImageView.setImage(gifImage);
        cardHover.setVisible(false);
    }
}
