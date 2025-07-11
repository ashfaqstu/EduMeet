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
import java.util.ResourceBundle;

import com.example.edumeet.models.*;


public class ExamsController implements Initializable {

    private CoursesEventHandler listener;
    private Course course;
    public void init(Course course, CoursesEventHandler listener) throws IOException {
        this.listener = listener;
        this.course= course;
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
    private FlowPane examPane;
    private void cardLoader() throws IOException {
        FXMLLoader examLoader = new FXMLLoader(getClass().getResource("examCards.fxml"));
        AnchorPane node = examLoader.load();

        //LessonCardConroller controller = examLoader.getController();
        //controller.init(a, this);
        examPane.getChildren().add(node);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            cardLoader();
            cardLoader();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
