package com.example.edumeet;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.example.edumeet.models.Course;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class TeacherAddCoursesController implements Initializable {
    @FXML
    private TextField courseName;
    @FXML
    private TextField courseCode;
    @FXML
    private ChoiceBox <String> courseType;
    @FXML
    private ChoiceBox <String> courseMonth;
    @FXML
    private ChoiceBox <String> courseYear;
    @FXML
    private Label popUpMessage;

    TeacherPanelController parentController;



    // UI handling

    @FXML
    private void addButtonClick(){
        if(courseName.getText().isEmpty() || courseCode.getText().isEmpty() ||
           courseType.getValue() == null || courseMonth.getValue() == null || courseYear.getValue() == null) {
            popUpMessage.setVisible(true);
            popUpMessage.setManaged(true);
            popUpMessage.setText("Please fill all fields");
            popUpMessage.setStyle("-fx-text-fill: red;");
            return;
        }
        popUpMessage.setVisible(false);
        popUpMessage.setManaged(false);
        String courseNameData = courseName.getText();
        String courseCodeData = courseCode.getText();
        String courseTypeData = courseType.getValue();
        String courseMonthData = courseMonth.getValue();
        String courseYearData = courseYear.getValue();
        Course course = new Course(courseNameData, courseCodeData, courseMonthData, courseYearData);

        course.setCourseType(courseTypeData);

        if(!Router.requestValidate()){
            return;
        }
        try {
            String courseId = ServerHandler.createCourse(SessionTracker.getSessionId(), course);
            course.setCourseId(courseId);
            System.out.println("Course created with ID: " + courseId);
            TeacherAddCoursesController newController = parentController.loadAddCourses();
            System.out.println("came here");
            newController.popUpMessage.setVisible(true);
            newController.popUpMessage.setManaged(true);
            newController.popUpMessage.setStyle("-fx-text-fill: green;");
            newController.popUpMessage.setText("Course created successfully!");

        } catch (Exception e) {
            if (e instanceof UnauthorizedAccessException) {
                Router.routToLogin();
                return;
            }
            popUpMessage.setVisible(true);
            popUpMessage.setManaged(true);
            popUpMessage.setStyle("-fx-text-fill: red;");
            popUpMessage.setText("Error creating course: " + e.getMessage());
            e.printStackTrace();
        }



    }




    void setParentController(TeacherPanelController parentController) {
        this.parentController = parentController;
    }



    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize the controller if needed
        System.out.println("TeacherAddCoursesController initialized");

        popUpMessage.setVisible(false);
        popUpMessage.setManaged(false);

        // Populate courseType, courseMonth, and courseYear with appropriate values
        courseType.getItems().addAll("Theory", "Sessional");
        courseMonth.getItems().addAll("JAN", "FEB", "MAR", "APR", "MAY", "JUN",
                                       "JUL", "AUG", "SEP", "OCT", "NOV", "DEC");
        List<String> years = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        int currentYear = now.getYear();
        for (int i = 5; i >= -10; i--) {
            years.add(String.valueOf(currentYear + i));
        }

        courseYear.getItems().addAll(years);
    }


}
