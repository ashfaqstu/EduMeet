package com.example.edumeet;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import com.example.edumeet.models.Course;
import com.example.edumeet.models.FileContent;
import com.example.edumeet.models.Lesson;

import javafx.fxml.Initializable;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import okhttp3.Route;
import javafx.scene.control.TextArea;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Button;


public class TeacherAddLessonsController implements Initializable {
    @FXML
    private ChoiceBox<String> coursesDropDown;
    @FXML
    private ChoiceBox<String> lessonsDropDown;
    @FXML
    private TextField lessonTitle;
    @FXML
    private TextArea lessonContent;
    @FXML
    private CheckBox setPublic;
    @FXML
    private Button saveLessonButton;
    @FXML
    private Label popUpMessage;
    @FXML
    private VBox attachmentsContainer;

    Course selectedCourseObj;
    Lesson selectedLessonObj;
    
    private List<String> filesToBeAdded = new ArrayList<>();
    private List<String> filesToBeRemoved = new ArrayList<>();


    @FXML
    private void submitButton(){
        if(selectedCourseObj==null || lessonTitle.getText().isEmpty() || lessonContent.getText().isEmpty()){
            popUpMessage.setVisible(true);
            popUpMessage.setManaged(true);
            popUpMessage.setText("Please fill all fields");
            popUpMessage.setStyle("-fx-text-fill: red;");
            return;
        }
        popUpMessage.setVisible(false);
        popUpMessage.setManaged(false);

        Lesson newLesson = new Lesson("");
        newLesson.setLessonName(lessonTitle.getText());
        newLesson.setLessonContent(lessonContent.getText());
        newLesson.setPublic(setPublic.isSelected());

        if(selectedLessonObj==null){
            if(!Router.requestValidate()){
                return;
            }
            try {
                String lessonId = ServerHandler.addLessonToCourse(SessionTracker.getSessionId(), newLesson, selectedCourseObj.getCourseId());
                newLesson.setLessonId(lessonId);
                System.out.println("Lesson added with ID: " + lessonId);
                TeacherAddLessonsController newController = parentController.loadAddLessons();
                newController.popUpMessage.setVisible(true);
                newController.popUpMessage.setManaged(true);
                newController.popUpMessage.setStyle("-fx-text-fill: green;");
                newController.popUpMessage.setText("Lesson Added successfully!");

            } catch (Exception e) {
                if (e instanceof UnauthorizedAccessException) {
                    Router.routToLogin();
                    return;
                }
                popUpMessage.setVisible(true);
                popUpMessage.setManaged(true);
                popUpMessage.setStyle("-fx-text-fill: red;");
                popUpMessage.setText("Error Adding lesson: " + e.getMessage());
                e.printStackTrace();
            }
        }else{
            newLesson.setLessonId(selectedLessonObj.getLessonId());
            if(!Router.requestValidate()){
                return;
            }
            try {
                ServerHandler.editLesson(SessionTracker.getSessionId(), newLesson);
                System.out.println("Lesson edited with ID: " + newLesson.getLessonId());
                TeacherAddLessonsController newController = parentController.loadAddLessons();
                newController.popUpMessage.setVisible(true);
                newController.popUpMessage.setManaged(true);
                newController.popUpMessage.setStyle("-fx-text-fill: green;");
                newController.popUpMessage.setText("Lesson Edited successfully!");

            } catch (Exception e) {
                if (e instanceof UnauthorizedAccessException) {
                    Router.routToLogin();
                    return;
                }
                popUpMessage.setVisible(true);
                popUpMessage.setManaged(true);
                popUpMessage.setStyle("-fx-text-fill: red;");
                popUpMessage.setText("Error Editing Lesson: " + e.getMessage());
                e.printStackTrace();
            }
        }
        try {
            System.out.println("here");
            ServerHandler.addAttachmentsByFileIdInLesson(SessionTracker.getSessionId(), newLesson.getLessonId(), filesToBeAdded);
            ServerHandler.deleteAttachmentsByFileIdInLesson(SessionTracker.getSessionId(), newLesson.getLessonId(), filesToBeRemoved);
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
        }
    }

    @FXML
    private void addAttachmentButtonClick() {
        // Logic to add an attachment
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Attachment");
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            byte[] fileBytes;
            String fileId;
            try {
                fileBytes = java.nio.file.Files.readAllBytes(selectedFile.toPath());
                fileId = ServerHandler.uploadFile(SessionTracker.getSessionId(), selectedFile.getName(), fileBytes);
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return;
            }catch(UnauthorizedAccessException e){
                System.out.println("Unauthorized Access: " + e.getMessage());
                Router.routToLogin();
                return;
            } catch (RuntimeException e) {
                System.out.println("Error uploading file: " + e.getMessage());
                e.printStackTrace();
                return;
            } catch (CouldNotConnectToServer e) {
                System.out.println("Could not connect to server: " + e.getMessage());
                return;
            }
            FileContent fileContent = new FileContent(fileId);
            fileContent.setFileName(selectedFile.getName());
            AttachmentFile attachmentFile = new AttachmentFile(fileContent);
            attachmentFile.addAttachment();
        }
    }


    Map<String, String> courseMap = new HashMap<>();
    Map<String,String> lessonMap = new HashMap<>();
    

    private void coursesDropDownSelected(String selectedCourse) {
        //getting course Id
        String courseId = courseMap.get(selectedCourse);

        //get the course and load the lessons
        if(!Router.requestValidate()){
            return;
        }
        try{
            String sessionId = SessionTracker.getSessionId();
            Course course = ServerHandler.getCourse(sessionId, courseId);
            selectedCourseObj = course;

            List<Lesson> lessons = course.getLessons();
            String addLessonOption = lessonsDropDown.getItems().get(0);
            lessonsDropDown.getItems().clear();
            lessonsDropDown.getItems().add(addLessonOption);

            for(Lesson lesson:lessons){
                String lessonInfo = lesson.getLessonName() + " ("+"By "+lesson.getCreatedBy()+")";
                lessonMap.put(lessonInfo, lesson.getLessonId());
                lessonsDropDown.getItems().add(lessonInfo);
            }

        }catch(UnauthorizedAccessException e1){
            System.out.println("Unauthorized Access "+e1.getMessage());
            Router.routToLogin();
            return;
        }catch(Exception e){
            System.out.println("Error fetching lessons: " + e.getMessage());
            e.printStackTrace();
            Router.routToLogin();
            return;
        }
    }
    private void lessonsDropDownSelected(String selectedLesson){
        if(lessonsDropDown.getItems().get(0).equals(selectedLesson)){
            selectedLessonObj = null;
            lessonTitle.setText("");
            lessonContent.setText("");
            loadAttachments(selectedLessonObj);
        }else{
            String lessonId = lessonMap.get(selectedLesson);
            if(!Router.requestValidate()){
                return;
            }
            try{
                String sessionId = SessionTracker.getSessionId();
                Lesson lesson = ServerHandler.getLesson(sessionId, lessonId);
                selectedLessonObj = lesson;
    
                lessonTitle.setText(lesson.getLessonName());
                lessonContent.setText(lesson.getLessonContent());
                setPublic.setSelected(lesson.isPublic());
                loadAttachments(selectedLessonObj);
    
            }catch(UnauthorizedAccessException e1){
                System.out.println("Unauthorized Access "+e1.getMessage());
                Router.routToLogin();
                return;
            }catch(Exception e){
                System.out.println("Error fetching lessons: " + e.getMessage());
                e.printStackTrace();
                Router.routToLogin();
                return;
            }
            
        }
    }
    
    @FXML
    void loadAttachments(Lesson lesson){
        attachmentsContainer.getChildren().clear();
        filesToBeAdded.clear();
        filesToBeRemoved.clear();
        if(lesson.getFiles() == null || lesson.getFiles().isEmpty()){
            return;
        }
        for(FileContent file:lesson.getFiles()){
            AttachmentFile attachmentFile = new AttachmentFile(file);
            attachmentFile.addAttachment();
        }
    }


    class AttachmentFile{
        FileContent fileContent;
        public AttachmentFile(FileContent fileContent) {
            this.fileContent = fileContent;
        }
        @FXML
        void addAttachment() {
            // Logic to add an attachment
            HBox attachmentBox;
            try {
                attachmentBox = FXMLLoader.load(getClass().getResource("fileAttachmentComponent.fxml"));
                Label fileNameLabel = (Label) attachmentBox.lookup("#fileNameLabel");
                if (fileNameLabel != null && fileContent != null && fileContent.getFileName() != null) {
                    fileNameLabel.setText(fileContent.getFileName());
                }
                Button removeButton = new Button("X");
                attachmentBox.getChildren().add(removeButton);
                removeButton.setOnAction(event -> {
                    attachmentsContainer.getChildren().remove(attachmentBox);
                    if(!filesToBeRemoved.contains(fileContent.getFileId())) {
                        filesToBeRemoved.add(fileContent.getFileId());
                    }
                });
                if(!filesToBeAdded.contains(fileContent.getFileId())) {
                    filesToBeAdded.add(fileContent.getFileId());
                }
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return;
            }
            attachmentsContainer.getChildren().add(attachmentBox);
        }

    }



    TeacherPanelController parentController;
    void setParentController(TeacherPanelController parentController) {
        // Set the parent controller if needed for further interactions
        this.parentController = parentController;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize the dropdowns and other UI components
        popUpMessage.setVisible(false);
        popUpMessage.setManaged(false);


        double lessonContentDefaultHeight = lessonContent.getPrefHeight();
        double lessonContentMaxHeight = lessonContent.getMaxHeight();
        List<String> courseInfos = new ArrayList<>();

        lessonContent.textProperty().addListener((obs, oldText, newText) -> {
            System.out.println("resizing");
            double newHeight = Math.max(lessonContentDefaultHeight, lessonContent.getFont().getSize() * (newText.split("\n").length + 1) + 20);
            System.out.println(lessonContentDefaultHeight + ", " + (lessonContent.getFont().getSize() * (newText.split("\n").length + 1) + 20));
            System.out.println("line count: " + newText.split("\n").length);
            System.out.println("font size: " + lessonContent.getFont().getSize());
            System.out.println(newHeight);
            lessonContent.setPrefHeight(
                newHeight > lessonContentMaxHeight ? lessonContentMaxHeight : newHeight
            );
            System.out.println("New height: " + lessonContent.getPrefHeight());
        });

        if(!Router.requestValidate()){
            return;
        }
        try{
            String sessionId = SessionTracker.getSessionId();
            List<Course> courses = ServerHandler.getAllCourses(sessionId);
            
            for (Course course : courses) {
                String courseInfo = course.getCourseCode() + " " + course.getCourseMonth() + ", " + course.getCourseYear() + " (" + course.getCourseName() + ")";
                courseMap.put(courseInfo, course.getCourseId());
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
            coursesDropDownSelected(newVal);
            // You can add your logic here to update lessonTitle or lessonContent

        });

        // Set default values or listeners if needed
        lessonsDropDown.getItems().add("Add Lesson");
        
        lessonsDropDown.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            // Handle selection change here
            System.out.println("Selected lesson: " + newVal);
            // You can add your logic here to update lessonTitle or lessonContent
            lessonsDropDownSelected(newVal);
        });
        
        
        
        setPublic.setSelected(false);
        
        System.out.println("TeacherAddLessonsController initialized");
    }

    
    

}
