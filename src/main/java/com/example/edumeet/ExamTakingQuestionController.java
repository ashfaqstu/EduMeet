package com.example.edumeet;

import com.example.edumeet.models.Question;

import javafx.fxml.FXML;
import javafx.scene.text.Text;
import javafx.scene.control.RadioButton;

public class ExamTakingQuestionController {

    @FXML
    private Text questionText;
    @FXML
    private RadioButton option1Radio;
    @FXML
    private RadioButton option2Radio;
    @FXML
    private RadioButton option3Radio;
    @FXML
    private RadioButton option4Radio;
    @FXML
    private Text option1Field;
    @FXML
    private Text option2Field;
    @FXML
    private Text option3Field;
    @FXML
    private Text option4Field;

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

        
    }

    public Question retrieveQuestion(){
        if(option1Radio.isSelected()) {
            question.setUserSelectedOptionIndex(0);
        } else if(option2Radio.isSelected()) {
            question.setUserSelectedOptionIndex(1);
        } else if(option3Radio.isSelected()) {
            question.setUserSelectedOptionIndex(2);
        } else if(option4Radio.isSelected()) {
            question.setUserSelectedOptionIndex(3);
        } else {
            question.setUserSelectedOptionIndex(-1); // No option selected
        }
        System.out.println("Selected option index: " + question.getUserSelectedOptionIndex());
        return question;
    }

    
}
