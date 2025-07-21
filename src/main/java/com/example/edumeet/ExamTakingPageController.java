package com.example.edumeet;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;


import com.example.edumeet.models.ExamScript;
import com.example.edumeet.models.Question;
import com.example.edumeet.models.Course;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ExamTakingPageController implements Initializable {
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
    private Button examSubmitButton;
    @FXML
    private Button examGoBackButton;


    private ExamScript examScript;
    private Course course;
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

    @FXML
    public void submitButtonClicked() {
        // Logic to handle submission of the exam
        Map<String, Integer> answers = new HashMap<>();
        for(Node node : questionsContainer.getChildren()) {
            if (node instanceof VBox) {
                VBox questionBox = (VBox) node;
                ExamTakingQuestionController controller = (ExamTakingQuestionController) questionBox.getProperties().get("controller");
                if (controller != null) {
                    Question question = controller.retrieveQuestion();
                    answers.put(question.getQuestionId(), question.getUserSelectedOptionIndex());
                }
            }
        }
        try {
            ServerHandler.takeExam(SessionTracker.getSessionId(), examScript.getExamScriptId(), answers);
            // Handle successful submission, e.g., show a success message or navigate to results
            popUpMessage.setText("Exam submitted successfully!");
            popUpMessage.setVisible(true);
            popUpMessage.setStyle("-fx-text-fill: green;");
            popUpMessage.setManaged(true);
            questionsContainer.getChildren().clear(); // Clear the questions container after submission
            examSubmitButton.setDisable(true); // Disable the submit button after submission
            examSubmitButton.setVisible(false); // Hide the submit button after submission
            examSubmitButton.setManaged(false);

            examGoBackButton.setDisable(false); // enable the go button after submission
            examGoBackButton.setVisible(true); // show the go button after submission
            examGoBackButton.setManaged(true); // Make the go button managed after submission

        } catch (UnauthorizedAccessException e) {
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            popUpMessage.setText("Failed to submit exam: " + e.getMessage());
            popUpMessage.setVisible(true);
            popUpMessage.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            e.printStackTrace();
        }


    }

    
    public void init(ExamScript examScript, Course course, CommonController commonController) {
        this.examScript = examScript;
        this.course = course;
        this.commonController = commonController;
        // Initialize UI components with exam script data
        // For example, set text fields, labels, etc. with exam details

        try {
            examScript = ServerHandler.getExamScript(SessionTracker.getSessionId(), examScript.getExamScriptId());
        } catch (UnauthorizedAccessException e) {
            // TODO Auto-generated catch block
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

        this.questions = examScript.getQuestions();

        for(Question question : questions) {
            // Load each question into the UI
            // This could involve creating a new UI component for each question
            // and adding it to a container in the scene
            FXMLLoader loader = new FXMLLoader(getClass().getResource("examTakingQuestion.fxml"));
            try {
                VBox questionBox = loader.load();
                ExamTakingQuestionController controller = loader.getController();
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

        examSubmitButton.setDisable(false);
        examSubmitButton.setVisible(true);
        examSubmitButton.setManaged(true);

        examGoBackButton.setDisable(true); // Initially disable the go back button
        examGoBackButton.setVisible(false); // Initially hide the go back button
        examGoBackButton.setManaged(false); // Initially make the go back button unmanaged

        

    }

    private CommonController commonController;
    public void setCommonController(CommonController commonController) {
        // This method can be used to set the common controller if needed
        // For example, if you want to access common methods or properties
        this.commonController = commonController;
    }

    
}
