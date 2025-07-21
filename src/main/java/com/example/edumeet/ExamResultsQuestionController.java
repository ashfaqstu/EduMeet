package com.example.edumeet;

import java.util.Map;

import com.example.edumeet.models.Question;

import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

public class ExamResultsQuestionController {
    @FXML
    private Text questionText;
    
    @FXML
    private Text option1Field;
    @FXML
    private Text option2Field;
    @FXML
    private Text option3Field;
    @FXML
    private Text option4Field;
    @FXML
    private HBox option1Box;
    @FXML
    private HBox option2Box;
    @FXML
    private HBox option3Box;
    @FXML
    private HBox option4Box;
    @FXML
    private Label verdictMessage;

    @FXML
    private Text questionExplanation;

    private Question question;
    
    public void init(Question question) {
        this.question = question;
    }

    public void loadQuestion() {
        questionText.setText(question.getQuestion());
        option1Field.setText(question.getOptions().get(0));
        option2Field.setText(question.getOptions().get(1));
        option3Field.setText(question.getOptions().get(2));
        option4Field.setText(question.getOptions().get(3));
        
        Map<Integer,HBox> optionBoxes = Map.of(
            0, option1Box,
            1, option2Box,
            2, option3Box,
            3, option4Box
        );

        questionExplanation.setText(question.getExplanation());

        int userSelectedOptionIndex = question.getUserSelectedOptionIndex();
        int correctOptionIndex = question.getCorrectOptionIndex();

        if(correctOptionIndex != -1) {
            HBox correctBox = optionBoxes.get(correctOptionIndex);
            if(correctBox.getStyleClass().contains("light-purple-elements")) {
                correctBox.getStyleClass().remove("light-purple-elements");
            }
            correctBox.getStyleClass().add("green-option");
            correctBox.getChildren().get(0).setStyle("-fx-font-weight: bold;");
            correctBox.getChildren().get(0).setStyle("-fx-fill: white;");
            correctBox.applyCss();
            correctBox.layout();
        }
        if(userSelectedOptionIndex != -1 && userSelectedOptionIndex != correctOptionIndex) {
            if(optionBoxes.get(userSelectedOptionIndex).getStyleClass().contains("light-purple-elements")) {
                optionBoxes.get(userSelectedOptionIndex).getStyleClass().remove("light-purple-elements");
            }
            optionBoxes.get(userSelectedOptionIndex).getStyleClass().add("red-option");
            optionBoxes.get(userSelectedOptionIndex).getChildren().get(0).setStyle("-fx-fill: white; -fx-font-weight: bold;");
        }

        if(userSelectedOptionIndex == -1){
            verdictMessage.setText("Skipped");
            verdictMessage.setStyle("-fx-text-fill: white;");
        } else if(userSelectedOptionIndex == correctOptionIndex) {
            verdictMessage.setText("Correct");
            verdictMessage.setStyle("-fx-text-fill: #4CAF50;");
        } else {
            verdictMessage.setText("Incorrect");
            verdictMessage.setStyle("-fx-text-fill: #DB4141;");
        }
    }

    
}
