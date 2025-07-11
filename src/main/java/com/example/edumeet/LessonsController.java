package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Stack;

import com.example.edumeet.models.*;


public class LessonsController implements Initializable {
    @FXML
    private AnchorPane backgroundMessage;
    private CoursesEventHandler listener;
    private Course course;
    private List<Lesson> lessons;
    public void init(Course course, CoursesEventHandler listener) throws IOException {
        this.listener = listener;
        this.course= course;
        try{
            if(!Router.requestValidate()) {
                return;
            }

            this.course = ServerHandler.getCourse(SessionTracker.getSessionId(), course.getCourseId());
            this.lessons = this.course.getLessons();

            for(Lesson lesson : lessons) {
                cardLoader(lesson);
            }
            if(lessons.isEmpty()) {
                backgroundMessage.setVisible(true);
                backgroundMessage.setManaged(true);
                System.out.println("No lessons found for this course");

            } else {
                System.out.println("Lessons loaded successfully");
            }
        }catch (Exception e) {
            e.printStackTrace();
            return;
        }
        setter();
    }
    //Data Management
    @FXML
    private Label CourseCode;
    @FXML
    private Label CourseName;
    private void setter() throws IOException {
        CourseCode.setText(course.getCourseCode());
        CourseName.setText(course.getCourseName());
    }

    //Event Handling
    @FXML
    private StackPane lessonsMainNode;
    @FXML
    public void backClicked() {
        listener.removeOverlayPane(lessonsMainNode);
    }
    @FXML
    private VBox cardPane;
    private void cardLoader(Lesson lesson) throws IOException {
        FXMLLoader lessonLoader = new FXMLLoader(getClass().getResource("lessonCards.fxml"));
        FlowPane node = lessonLoader.load();

        LessonCardController controller = lessonLoader.getController();
        controller.init(lesson);
        cardPane.getChildren().add(node);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        backgroundMessage.setVisible(false);
        backgroundMessage.setManaged(false);
        // try {
        //     //course list lesson
            
            
            
        // } catch (IOException e) {
        //     throw new RuntimeException(e);
        // }

    }
}
