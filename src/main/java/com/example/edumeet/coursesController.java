package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.example.edumeet.models.*;

public class coursesController implements Initializable, CoursesEventHandler{
    //Lessons Management
    @FXML
    private StackPane coursesOverlayPane;

    @Override
    public void onLessonSelected(Course course) throws IOException {
        FXMLLoader lessonLoader = new FXMLLoader(getClass().getResource("lessons.fxml"));
        StackPane node = lessonLoader.load();
        LessonsController controller = lessonLoader.getController();
        controller.init(course,this);
        coursesOverlayPane.getChildren().add(node);

    }

    //Exam Management
    @Override
    public void onExamSelected(Course course) throws IOException {
            FXMLLoader examLoader = new FXMLLoader(getClass().getResource("exams.fxml"));
            StackPane node = examLoader.load();
            ExamsController controller = examLoader.getController();
            controller.init(course,this);
            coursesOverlayPane.getChildren().add(node);
    }
    @Override
    public void removeOverlayPane(StackPane pane) {
        coursesOverlayPane.getChildren().remove(pane);
    }

    //Card Loader
    private void cardLoader(Course a, double i) throws IOException {
        FXMLLoader coursesLoader = new FXMLLoader(getClass().getResource("coursesCard.fxml"));
        StackPane node = coursesLoader.load();

        CoursesCardController controller = coursesLoader.getController();
        controller.init(a,i,this);
        coursesContainer.getChildren().add(node);
    }

    @FXML
    private FlowPane coursesContainer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Create a Course object for each iteration or dynamically set it
        String sessionId = SessionTracker.getSessionId();
        if (sessionId == null) {
            try {
                StackPane loginPane = FXMLLoader.load(getClass().getResource("login.fxml"));
                coursesOverlayPane.getChildren().setAll(loginPane);
            } catch (IOException e) {
                throw new RuntimeException("Unable to load login page", e);
            }
            return;
        }
        List<Course> courses = ServerHandler.getAllCourses(sessionId);

        
        Course a = new Course("Sessional", "CSE 106", "FEB", "2025");
        Course b = new Course("Sessional", "CSE 107", "MAR", "2025");
        Course c = new Course("Sessional", "CSE 108", "APR", "2025");
        Course d = new Course("Sessional", "CSE 109", "APR", "2025");

        // If you want to keep only the first course in the list:
        courses = new ArrayList<Course>();
        courses.add(ServerHandler.getAllCourses(sessionId).get(0));

        try {
            cardLoader(a, 0.5);
            cardLoader(b, 0.6);
            cardLoader(c, 0.7);
            cardLoader(d, 0.8);
            cardLoader(a, 0.5);
            cardLoader(b, 0.6);
            cardLoader(c, 0.7);
            cardLoader(d, 0.8);
            cardLoader(a, 0.5);
            cardLoader(b, 0.6);
            cardLoader(c, 0.7);
            cardLoader(d, 0.8);
            cardLoader(a, 0.5);
            cardLoader(b, 0.6);
            cardLoader(c, 0.7);
            cardLoader(d, 0.8);
            System.out.println(courses.size() + " courses found.");
            for (Course course : courses) {
                cardLoader(course, 0.5);
            }
            // cardLoader(a, 0.5);
            // cardLoader(b, 0.6);
            // cardLoader(c, 0.7);
            // cardLoader(d, 0.8);


        } catch (IOException e) {
            throw new RuntimeException("Error loading course cards", e);
        }
    }


}
