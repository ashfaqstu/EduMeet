package com.example.edumeet;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class TeacherPanelController implements Initializable{
    @FXML
    private VBox teacherContent;
    @FXML 
    private Button addCoursesButton;
    @FXML 
    private Button addLessonsButton;
    


    @FXML
    private void addCoursesButtonClick() {
        System.out.println("Add Courses button clicked");
        // Handle the button click event
        loadAddCourses();
    }
    @FXML
    private void addLessonsButtonClick() {
        System.out.println("Add Lesson button clicked");
        // Handle the button click event
        loadAddLessons();
        System.out.println("loadAddLessons called");
    }
    @FXML
    private void enrollRequestsButtonClick() {
        System.out.println("Enroll Requests button clicked");
        // Handle the button click event
        loadEnrollRequests();
        System.out.println("loadEnrollRequests called");
    }
    
    @FXML
    private void examManagerButtonClick() {
        System.out.println("Exam Manager button clicked");
        // Handle the button click event
        FXMLLoader loader = new FXMLLoader(getClass().getResource("teacherExamManager.fxml"));
        try {
            Pane page = loader.load();
            TeacherExamManagerController controller = loader.getController();
            controller.setParentController(this);
            teacherContent.getChildren().clear();
            teacherContent.getChildren().setAll(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public TeacherExamManagerController loadTeacherExamManager() {
        System.out.println("Loading Teacher Exam Manager");
        FXMLLoader loader = new FXMLLoader(getClass().getResource("teacherExamManager.fxml"));
        try {
            Pane page = loader.load();
            TeacherExamManagerController controller = loader.getController();
            controller.setParentController(this);
            teacherContent.getChildren().clear();
            teacherContent.getChildren().setAll(page);
            return controller;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @FXML
    private void classManagerButtonClick() {
        System.out.println("Class Manager button clicked");
        // Handle the button click event
        FXMLLoader loader = new FXMLLoader(getClass().getResource("teacherClassManager.fxml"));
        try {
            Pane page = loader.load();
            TeacherClassManagerController controller = loader.getController();
            controller.setParentController(this);
            teacherContent.getChildren().clear();
            teacherContent.getChildren().setAll(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // TODO Auto-generated method stub
        loadAddCourses();
        System.out.println("TeacherPanelController initialized");
    }


    TeacherAddCoursesController loadAddCourses() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("teacherAddCourses.fxml"));
        System.out.println("Loading teacherAddCourses.fxml");
        try {
            VBox page = loader.load();
            TeacherAddCoursesController controller = loader.getController();
            controller.setParentController(this);
            teacherContent.getChildren().clear();
            teacherContent.getChildren().setAll(page);
            return controller;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    TeacherAddLessonsController loadAddLessons() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("teacherAddLessons.fxml"));
        try {
            VBox page = loader.load();
            TeacherAddLessonsController controller = loader.getController();
            controller.setParentController(this);
            teacherContent.getChildren().clear();
            teacherContent.getChildren().setAll(page);
            return controller;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    TeacherEnrollRequestsController loadEnrollRequests(){
        FXMLLoader loader = new FXMLLoader(getClass().getResource("teacherEnrollRequests.fxml"));
        try {
            VBox page = loader.load();
            TeacherEnrollRequestsController controller = loader.getController();
            controller.setParentController(this);
            teacherContent.getChildren().clear();
            teacherContent.getChildren().setAll(page);
            return controller;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
