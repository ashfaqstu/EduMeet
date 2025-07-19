package com.example.edumeet;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.almasb.fxgl.entity.action.Action;
import com.example.edumeet.models.Question;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class TeacherExamManagerQuestionController implements Initializable{
    @FXML
    private TextArea questionText;
    @FXML
    private VBox questionOptionsContainer;
    @FXML
    private TextArea questionExplanation;
    @FXML
    private RadioButton option1Radio;
    @FXML
    private RadioButton option2Radio;
    @FXML
    private RadioButton option3Radio;
    @FXML
    private RadioButton option4Radio;

    @FXML
    private TextField option1Field;
    @FXML
    private TextField option2Field;
    @FXML
    private TextField option3Field;
    @FXML
    private TextField option4Field;



    private Question question;
    private VBox questionContainer;
    private VBox questionBox;



    
    
    

    public void setQuestion(Question question) {
        this.question = question;

        // Initialize UI components with question data
        // For example, set text fields, labels, etc. with question details
    }
    public void setQuestionContainer(VBox questionContainer) {
        this.questionContainer = questionContainer;
    }

    public void setQuestionBox(VBox questionBox) {
        this.questionBox = questionBox;
    }


    public void loadQuestion() {
        // Logic to load question details into the UI components
        // For example, set text fields, labels, etc. with question details
        // This method can be called after setting the question object
        questionText.setText(question.getQuestion());
        option1Field.setText(question.getOptions().size() > 0 ? question.getOptions().get(0) : "");
        option2Field.setText(question.getOptions().size() > 1 ? question.getOptions().get(1) : "");
        option3Field.setText(question.getOptions().size() > 2 ? question.getOptions().get(2) : "");
        option4Field.setText(question.getOptions().size() > 3 ? question.getOptions().get(3) : "");

        questionExplanation.setText(question.getExplanation() != null ? question.getExplanation() : "");

        if(question.getCorrectOptionIndex()!=-1){
            if(question.getCorrectOptionIndex() == 0){
                option1Radio.setSelected(true);
            }else if(question.getCorrectOptionIndex() == 1){
                option2Radio.setSelected(true);
            }else if(question.getCorrectOptionIndex() == 2){
                option3Radio.setSelected(true);
            }else if(question.getCorrectOptionIndex() == 3){
                option4Radio.setSelected(true);
            }
        }

        questionContainer.getChildren().add(questionBox);   
    }

    public void selectOption1(ActionEvent event) {
        option1Radio.setSelected(true);
        option2Radio.setSelected(false);
        option3Radio.setSelected(false);
        option4Radio.setSelected(false);
        question.setCorrectOptionIndex(0);
    }
    public void selectOption2(ActionEvent event) {
        option1Radio.setSelected(false);
        option2Radio.setSelected(true);
        option3Radio.setSelected(false);
        option4Radio.setSelected(false);
        question.setCorrectOptionIndex(1);
    }
    public void selectOption3(ActionEvent event) {
        option1Radio.setSelected(false);
        option2Radio.setSelected(false);
        option3Radio.setSelected(true);
        option4Radio.setSelected(false);
        question.setCorrectOptionIndex(2);
    }
    public void selectOption4(ActionEvent event) {
        option1Radio.setSelected(false);
        option2Radio.setSelected(false);
        option3Radio.setSelected(false);
        option4Radio.setSelected(true);
        question.setCorrectOptionIndex(3);
    }

    public Question retrieveQuestion(){
        // Validation: Question text must not be empty
        String qText = questionText.getText();
        if (qText == null || qText.trim().isEmpty()) {
            throw new IllegalArgumentException("Question text cannot be empty.");
        }

        // Validation: All options must be filled
        List<String> options = new ArrayList<>();
        if (option1Field.getText() == null || option1Field.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Option 1 cannot be empty.");
        }
        if (option2Field.getText() == null || option2Field.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Option 2 cannot be empty.");
        }
        if (option3Field.getText() == null || option3Field.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Option 3 cannot be empty.");
        }
        if (option4Field.getText() == null || option4Field.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Option 4 cannot be empty.");
        }
        options.add(option1Field.getText());
        options.add(option2Field.getText());
        options.add(option3Field.getText());
        options.add(option4Field.getText());

        // Validation: One correct option must be selected
        int correctIndex = -1;
        if(option1Radio.isSelected()){
            correctIndex = 0;
        }else if(option2Radio.isSelected()){
            correctIndex = 1;
        }else if(option3Radio.isSelected()){
            correctIndex = 2;
        }else if(option4Radio.isSelected()){
            correctIndex = 3;
        }
        if (correctIndex == -1) {
            throw new IllegalArgumentException("Please select the correct option.");
        }

        question.setQuestion(qText);
        question.setOptions(options);
        question.setExplanation(questionExplanation.getText());
        question.setCorrectOptionIndex(correctIndex);

        return question;
    }

    private TeacherExamManagerController parentController;
    public void setParentController(TeacherExamManagerController parentController) {
        this.parentController = parentController;
    }

    public void removeQuestionFromUI() {
        // Logic to remove this question from the UI
        // For example, remove the questionBox from questionContainer
        questionContainer.getChildren().remove(questionBox);
    }

    @FXML
    private void removeQuestionButtonClick() {
        System.out.println("Remove Question button clicked");
        // Handle the button click event
        removeQuestionFromUI();
        // List<Question> questionsToBeAdded = parentController.getQuestionsToBeAdded();
        // if(questionsToBeAdded.contains(question)) {
        //     questionsToBeAdded.remove(question);
        // }else {
        //     parentController.getQuestionsToBeRemoved().add(question);
        // }
    }



    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize any necessary components or data here
        // if (question != null) {
        //     loadQuestion();

        // }

    }

}
