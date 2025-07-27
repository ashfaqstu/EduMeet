package com.example.edumeet;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import com.example.edumeet.models.Course;
import com.example.edumeet.models.ExamScript;
import com.example.edumeet.models.Question;
import com.example.edumeet.models.ScheduledClass;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class TeacherClassManagerController implements Initializable {
    @FXML
    private ChoiceBox<String> coursesDropDown;
    
    @FXML
    private TextField className;
    @FXML
    private VBox classContainer;
    
    @FXML
    private DatePicker dateBox;
    @FXML
    private ComboBox<String> hourBox;
    @FXML
    private ComboBox<String> minuteBox;
    @FXML
    private Label popUpMessage;
    
    



    private Map<String, Course> courseMap = new HashMap<>();
    private List<String> courseInfos = new java.util.ArrayList<>();

    private Map<String, ExamScript> examScriptMap = new HashMap<>();
    private List<String> examScriptInfos = new java.util.ArrayList<>();

    


    Course selectedCourseObj;
    ExamScript selectedExamScriptObj;




    // private void coursesDropDownSelected(String selectedCourse) {
    //     //getting course Id
    //     selectedCourseObj = courseMap.get(selectedCourse);

    //     //get the course and load the lessons
    //     if(!Router.requestValidate()){
    //         return;
    //     }
    //     try{
    //         String sessionId = SessionTracker.getSessionId();
    //         Course course = ServerHandler.getCourse(sessionId, selectedCourseObj.getCourseId());
    //         selectedCourseObj = course;

    //         List<ExamScript> examScripts = course.getExamScriptList();
    //         String addExamScriptOption = examScriptTitleDropDown.getItems().get(0);
    //         examScriptTitleDropDown.getItems().clear();
    //         examScriptTitleDropDown.getItems().add(addExamScriptOption);

    //         for(ExamScript examScript:examScripts){
    //             String examScriptInfo = examScript.getTopicName() + " ("+"By "+examScript.getCreatedBy()+")";
    //             examScriptMap.put(examScriptInfo, examScript);
    //             examScriptTitleDropDown.getItems().add(examScriptInfo);
    //         }

    //     }catch(UnauthorizedAccessException e1){
    //         System.out.println("Unauthorized Access "+e1.getMessage());
    //         Router.routToLogin();
    //         return;
    //     }catch(Exception e){
    //         System.out.println("Error fetching examScripts: " + e.getMessage());
    //         e.printStackTrace();
    //         Router.routToLogin();
    //         return;
    //     }
    // }


    public void showErrorMessage(String message) {
        // Implement a method to show error messages to the user
        popUpMessage.setVisible(true);
        popUpMessage.setManaged(true);
        popUpMessage.setText("Please fill all fields");
        popUpMessage.setStyle("-fx-text-fill: red;");
        System.out.println("Error: " + message);
    }
    public void showSuccessMessage(String message) {
        // Implement a method to show success messages to the user
        popUpMessage.setVisible(true);
        popUpMessage.setManaged(true);
        popUpMessage.setText(message);
        popUpMessage.setStyle("-fx-text-fill: green;");
        System.out.println("Success: " + message);
    }

    @FXML
    public void scheduleClassButtonClicked(){
        if(selectedCourseObj==null || dateBox.getValue() == null || hourBox.getSelectionModel().isEmpty() || minuteBox.getSelectionModel().isEmpty()){
            showErrorMessage("Please fill all fields");
            return;
        }
        popUpMessage.setVisible(false);
        popUpMessage.setManaged(false);

        ScheduledClass newScheduledClass = new ScheduledClass("");

        newScheduledClass.setClassName(className.getText());
        newScheduledClass.setCourseId(selectedCourseObj.getCourseId());
        newScheduledClass.setCourseCode(selectedCourseObj.getCourseCode());

        
        LocalDateTime scheduledFor = LocalDateTime.of(dateBox.getValue(), 
            LocalDateTime.of(0, 1, 1, Integer.parseInt(hourBox.getValue()), Integer.parseInt(minuteBox.getValue())).toLocalTime());
        newScheduledClass.setScheduledFor(scheduledFor);

        newScheduledClass.setScheduledFor(scheduledFor);


        if(!Router.requestValidate()){
            return;
        }
        try{
            String sessionId = SessionTracker.getSessionId();
            ServerHandler.scheduleClass(sessionId, newScheduledClass);
            // Clear the questions container after saving
            classContainer.getChildren().clear();
            loadScheduledClasses();
        }catch(UnauthorizedAccessException e){
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }



       
    @FXML
    void loadScheduledClasses() {
        classContainer.getChildren().clear();
        if(!Router.requestValidate()){
            return;
        }
        try {
            List<ScheduledClass> scheduledClasses = ServerHandler.getScheduledClassesTeacher(SessionTracker.getSessionId());
            for (ScheduledClass scheduledClass : scheduledClasses) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("teacherClassManagerClass.fxml"));
                VBox classBox = loader.load();
                TeacherClassManagerClassController controller = loader.getController();
                controller.init(scheduledClass);
                controller.setParentController(this);
                classContainer.getChildren().add(classBox);
            }
        } catch (UnauthorizedAccessException e) {
            // TODO Auto-generated catch block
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


    



    private TeacherPanelController parentController;
    public void setParentController(TeacherPanelController parentController) {
        this.parentController = parentController;
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialization logic can be added here if needed.
        init();
    }

    private void init(){
        for(int i=0;i<24;i++){
            hourBox.getItems().add(String.format("%02d", i));
        }
        for(int i=0;i<60;i++){
            minuteBox.getItems().add(String.format("%02d", i));
        }
        try{
            String sessionId = SessionTracker.getSessionId();
            List<Course> courses = ServerHandler.getAllCourses(sessionId);
            
            for (Course course : courses) {
                String courseInfo = course.getCourseCode() + " " + course.getCourseMonth() + ", " + course.getCourseYear() + " (" + course.getCourseName() + ")";
                courseMap.put(courseInfo, course);
                courseInfos.add(courseInfo);
            }

            
        }catch(UnauthorizedAccessException e1){
            System.out.println("Unauthorized access: " + e1.getMessage());
            Router.routToLogin();
            return;
        }catch(Exception e){
            System.out.println("Error fetching courses: " + e.getMessage());
            e.printStackTrace();
            Router.routToLogin();
            return;
        }


        for(String courseInfo : courseInfos){
            coursesDropDown.getItems().add(courseInfo);
        }

        coursesDropDown.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            // Handle selection change here
            System.out.println("Selected course: " + newVal);
            
            selectedCourseObj = courseMap.get(newVal);
            // coursesDropDownSelected(newVal);

            // You can add your logic here to update lessonTitle or lessonContent

        });

        loadScheduledClasses();

        
    }



    
}
