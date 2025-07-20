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
import com.example.edumeet.models.FileContent;
import com.example.edumeet.models.Lesson;
import com.example.edumeet.models.Question;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class TeacherExamManagerController implements Initializable {
    // This class is currently empty, but you can add methods and fields as needed
    // to manage the teacher exam functionalities.
    @FXML
    private ChoiceBox<String> coursesDropDown;
    @FXML 
    private ChoiceBox<String> examScriptTitleDropDown;
    @FXML
    private TextField examScriptTopicName;
    @FXML
    private VBox questionsContainer;
    @FXML
    private CheckBox setPublic;
    @FXML
    private CheckBox allowExam;
    @FXML
    private CheckBox publishResult;
    @FXML
    private DatePicker dateBox;
    @FXML
    private ComboBox<String> hourBox;
    @FXML
    private ComboBox<String> minuteBox;
    @FXML
    private Label popUpMessage;
    @FXML
    private TextField examDuration;






    @FXML
    public void addQuestionButtonClicked() {
        // Logic to add a new question
        Question newQuestion = new Question("");
        newQuestion.setQuestion("");
        newQuestion.setOptions(new ArrayList<>());
        newQuestion.setCorrectOptionIndex(-1); // No correct option initially
        newQuestion.setExplanation("");
        
        QuestionUI questionUI = new QuestionUI(newQuestion);
        questionUI.addQuestionToUI();
    }


    



    private Map<String, Course> courseMap = new HashMap<>();
    private List<String> courseInfos = new java.util.ArrayList<>();

    private Map<String, ExamScript> examScriptMap = new HashMap<>();
    private List<String> examScriptInfos = new java.util.ArrayList<>();

    private List<Question> questionsToBeAdded = new ArrayList<>();
    public List<Question> getQuestionsToBeAdded() {
        return questionsToBeAdded;
    }
    private List<Question> questionsToBeRemoved = new ArrayList<>();
    public List<Question> getQuestionsToBeRemoved() {
        return questionsToBeRemoved;
    }


    Course selectedCourseObj;
    ExamScript selectedExamScriptObj;




    private void coursesDropDownSelected(String selectedCourse) {
        //getting course Id
        selectedCourseObj = courseMap.get(selectedCourse);

        //get the course and load the lessons
        if(!Router.requestValidate()){
            return;
        }
        try{
            String sessionId = SessionTracker.getSessionId();
            Course course = ServerHandler.getCourse(sessionId, selectedCourseObj.getCourseId());
            selectedCourseObj = course;

            List<ExamScript> examScripts = course.getExamScriptList();
            String addExamScriptOption = examScriptTitleDropDown.getItems().get(0);
            examScriptTitleDropDown.getItems().clear();
            examScriptTitleDropDown.getItems().add(addExamScriptOption);

            for(ExamScript examScript:examScripts){
                String examScriptInfo = examScript.getTopicName() + " ("+"By "+examScript.getCreatedBy()+")";
                examScriptMap.put(examScriptInfo, examScript);
                examScriptTitleDropDown.getItems().add(examScriptInfo);
            }

        }catch(UnauthorizedAccessException e1){
            System.out.println("Unauthorized Access "+e1.getMessage());
            Router.routToLogin();
            return;
        }catch(Exception e){
            System.out.println("Error fetching examScripts: " + e.getMessage());
            e.printStackTrace();
            Router.routToLogin();
            return;
        }
    }


    private void examScriptTitleDropDownSelected(String selectedExamScript){

        if(examScriptTitleDropDown.getItems().get(0).equals(selectedExamScript)){
            selectedExamScriptObj = null;
            examScriptTopicName.setText("");
            hourBox.getSelectionModel().clearSelection();
            minuteBox.getSelectionModel().clearSelection();
            dateBox.setValue(null);
            examDuration.setText("");
            setPublic.setSelected(false);
            allowExam.setSelected(false);
            publishResult.setSelected(false);
            
            questionsContainer.getChildren().clear();

        }else{
            ExamScript examScriptObj = examScriptMap.get(selectedExamScript);
            if(!Router.requestValidate()){
                return;
            }
            try{
                String sessionId = SessionTracker.getSessionId();
                selectedExamScriptObj = ServerHandler.getExamScript(sessionId, examScriptObj.getExamScriptId());

                examScriptTopicName.setText(selectedExamScriptObj.getTopicName());
                
                setPublic.setSelected(selectedExamScriptObj.isPublic());
                allowExam.setSelected(selectedExamScriptObj.isExamAllowed());
                publishResult.setSelected(selectedExamScriptObj.isResultPublished());
                examDuration.setText(String.valueOf(selectedExamScriptObj.getExamDurationInMinutes()));
                LocalDateTime scheduledFor = selectedExamScriptObj.getScheduledFor();

                if(scheduledFor != null) {
                    hourBox.getSelectionModel().select(scheduledFor.getHour());
                    minuteBox.getSelectionModel().select(scheduledFor.getMinute());
                    dateBox.setValue(scheduledFor.toLocalDate());
                }

                loadQuestions(selectedExamScriptObj);

            }catch(UnauthorizedAccessException e1){
                System.out.println("Unauthorized Access "+e1.getMessage());
                Router.routToLogin();
                return;
            }catch(Exception e){
                System.out.println("Error fetching lessons: " + e.getMessage());
                e.printStackTrace();
                return;
            }
            
        }
    }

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
    public void saveExamButtonClicked(){
        if(selectedCourseObj==null || examScriptTopicName.getText().isEmpty() || dateBox.getValue() == null || hourBox.getSelectionModel().isEmpty() || minuteBox.getSelectionModel().isEmpty()|| examDuration.getText().isEmpty()){
            showErrorMessage("Please fill all fields");
            return;
        }
        popUpMessage.setVisible(false);
        popUpMessage.setManaged(false);

        ExamScript newExamScript = new ExamScript("");
        if(selectedExamScriptObj != null){
            newExamScript.setExamScriptId(selectedExamScriptObj.getExamScriptId());
        }
        newExamScript.setTopicName(examScriptTopicName.getText());
        newExamScript.setPublic(setPublic.isSelected());
        newExamScript.setExamAllowed(allowExam.isSelected());
        newExamScript.setResultPublished(publishResult.isSelected());
        newExamScript.setExamDurationInMinutes(examDuration.getText().isEmpty() ? 0 : Integer.parseInt(examDuration.getText()));
        LocalDateTime scheduledFor = LocalDateTime.of(dateBox.getValue(), 
            LocalDateTime.of(0, 1, 1, Integer.parseInt(hourBox.getValue()), Integer.parseInt(minuteBox.getValue())).toLocalTime());
        newExamScript.setScheduledFor(scheduledFor);
        List<Question> newExamScriptQuestions = new ArrayList<>();

        for(javafx.scene.Node node : questionsContainer.getChildren()) {
            if (node instanceof VBox) {
                VBox questionBox = (VBox) node;
                TeacherExamManagerQuestionController questionController = (TeacherExamManagerQuestionController) questionBox.getProperties().get("controller");
                if (questionController == null) {
                    continue;
                }
                try{
                    Question question = questionController.retrieveQuestion();
                    newExamScriptQuestions.add(question);

                }catch(Exception e){
                    System.out.println("Error retrieving question: " + e.getMessage());
                    showErrorMessage(e.getMessage());
                    return;
                }
                
            }
        }
        newExamScript.setQuestions(newExamScriptQuestions);

        if(!Router.requestValidate()){
            return;
        }
        try{
            String sessionId = SessionTracker.getSessionId();
            if(selectedExamScriptObj == null){
                ServerHandler.createExamScript(sessionId, selectedCourseObj.getCourseId(), newExamScript);
            }else{
                ServerHandler.updateExamScript(sessionId, newExamScript);
            }
            // Clear the questions container after saving
            TeacherExamManagerController newExamManagerController= parentController.loadTeacherExamManager();
            newExamManagerController.showSuccessMessage("Exam Script saved successfully!");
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
    void loadQuestions(ExamScript examScript) {
        questionsContainer.getChildren().clear();
        questionsToBeAdded.clear();
        questionsToBeRemoved.clear();
        if(examScript.getQuestions() == null || examScript.getQuestions().isEmpty()){
            return;
        }
        for(Question question:examScript.getQuestions()){
            QuestionUI questionUI = new QuestionUI(question);
            questionUI.addQuestionToUI();
        }
    }


    class QuestionUI {
        Question question;
        public QuestionUI(Question question) {
            this.question = question;
        }
            // Initialize UI components for the question here
        void addQuestionToUI(){
            // Logic to add this question to the UI
            // For example, create a new UI component for this question and add it to questionsContainer
            FXMLLoader loader = new FXMLLoader(getClass().getResource("teacherExamManagerQuestion.fxml"));
            try {
                VBox questionBox = loader.load();
                TeacherExamManagerQuestionController controller = loader.getController();
                controller.setQuestion(question);
                controller.setQuestionContainer(questionsContainer);
                controller.setQuestionBox(questionBox);
                controller.setParentController(TeacherExamManagerController.this);
                controller.loadQuestion();
                // Store the controller in the VBox's properties for later retrieval
                questionBox.getProperties().put("controller", controller);
                // questionsContainer.getChildren().add(questionBox);
            } catch (IOException e) {
                e.printStackTrace();
            }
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
            if(selectedExamScriptObj != null) {
                init();
                if (newVal != null && courseMap.containsKey(newVal)) {
                    coursesDropDownSelected(newVal);
                }else{
                    coursesDropDown.getSelectionModel().clearSelection();
                    selectedCourseObj = null;
                    return;
                }
                
            }
            selectedCourseObj = courseMap.get(newVal);
            coursesDropDownSelected(newVal);

            // You can add your logic here to update lessonTitle or lessonContent

        });

        examScriptTitleDropDown.getItems().add("Add Exam Script");

        examScriptTitleDropDown.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            // Handle selection change here
            System.out.println("Selected exam script: " + newVal);
            // You can add your logic here to update lessonTitle or lessonContent
            examScriptTitleDropDownSelected(newVal);
        });
    }



    
    // Add methods to handle exam management functionalities here.


    
}
