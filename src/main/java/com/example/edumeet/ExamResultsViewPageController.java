package com.example.edumeet;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import com.example.edumeet.models.Course;
import com.example.edumeet.models.Exam;
import com.example.edumeet.models.ExamScript;
import com.example.edumeet.models.Question;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ExamResultsViewPageController implements Initializable {
    @FXML
    private VBox questionsContainer;
    @FXML
    private Label examTitle;
    @FXML
    private Label courseCode;
    @FXML
    private Label examSchedule;
    @FXML
    private Label examDuration;
    @FXML
    private Label examCreatedBy;
    @FXML
    private Label popUpMessage;
    @FXML
    private Label totalQuestionCount;
    @FXML
    private Label correctAnswerCount;
    @FXML
    private Label wrongAnswerCount;
    @FXML
    private Label skippedCount;
    
    @FXML
    private Button examGoBackButton;


    private ExamScript examScript;
    private Exam exam;
    private List<Question> questions;

    @FXML
    public void examGoBackButtonClicked() {
        // Logic to handle going back to the previous page
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("courses.fxml"));
        try {
            StackPane page=loader.load();
            CoursesController coursesController = loader.getController();
            coursesController.setCommonController(commonController); // Set the common controller reference
            commonController.getLayout().setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    


    public void init(ExamScript examScript, Course course, CommonController commonController) {
        this.examScript = examScript;
        this.commonController = commonController;
        // Initialize UI components with exam script data
        // For example, set text fields, labels, etc. with exam details

        try {
            exam = ServerHandler.viewResult(SessionTracker.getSessionId(), examScript.getExamScriptId());
        } catch (UnauthorizedAccessException e) {
            // TODO Auto-generated catch block
            Router.routToLogin();
            e.printStackTrace();
            Router.routToLogin();
        } catch (RuntimeException e) {
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            e.printStackTrace();
        }
        
        
        examTitle.setText(examScript.getTopicName());
        courseCode.setText(course.getCourseCode());
        // Parse and format the scheduled date/time nicely
        try {
            java.time.LocalDateTime dateTime = examScript.getScheduledFor();
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
            examSchedule.setText(dateTime.format(formatter));
        } catch (Exception e) {
            examSchedule.setText(examScript.getScheduledFor().toString()); // fallback to raw string if parsing fails
        }
        examDuration.setText(examScript.getExamDurationInMinutes() + " min");
        examCreatedBy.setText(examScript.getCreatedBy());
        totalQuestionCount.setText(String.valueOf(exam.getTotalQuestions()));
        correctAnswerCount.setText(String.valueOf(exam.getCorrectAnswersCount()));
        wrongAnswerCount.setText(String.valueOf(exam.getWrongAnswersCount()));
        skippedCount.setText(String.valueOf(exam.getSkippedQuestionsCount()));

        this.questions = exam.getQuestions();

        for(Question question : questions) {
            // Load each question into the UI
            // This could involve creating a new UI component for each question
            // and adding it to a container in the scene
            FXMLLoader loader = new FXMLLoader(getClass().getResource("examResultsQuestion.fxml"));
            try {
                VBox questionBox = loader.load();
                ExamResultsQuestionController controller = loader.getController();
                controller.init(question);
                controller.loadQuestion(); // Load question details into the UI components
                // Store the controller in the VBox's properties for later retrieval
                questionBox.getProperties().put("controller", controller);
                questionsContainer.getChildren().add(questionBox);
            } catch (IOException e) {
                e.printStackTrace();
            }
            

        }

        
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialization logic for the ExamTakingPageController
        // This method can be used to set up any necessary data or UI components
        popUpMessage.setVisible(false);
        popUpMessage.setManaged(false);

        
        

    }

    private CommonController commonController;
    public void setCommonController(CommonController commonController) {
        // This method can be used to set the common controller if needed
        // For example, if you want to access common methods or properties
        this.commonController = commonController;
    }

    
}
