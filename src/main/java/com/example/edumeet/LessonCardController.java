package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

import java.net.URL;
import java.util.ResourceBundle;
import com.example.edumeet.models.*;

public class LessonCardController implements Initializable {
    @FXML
    private HBox dropBox;
//    @FXML
//    private Label lessonName;
    @FXML
    private Text lessonSummary;

    private Lesson lesson;
    @FXML
    private void dropDownClicked(MouseEvent event) {
        dropBox.setVisible(!dropBox.isVisible());
        dropBox.setManaged(!dropBox.isManaged());
        System.out.println("clicked");
    }
    public void init(Lesson lesson){
        this.lesson = lesson;
        setter();
    }
    private void setter(){
        //set the lesson from course
        // lessonSummary.setText(lesson.getLessonContent());
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dropBox.setVisible(false);
        dropBox.setManaged(false);
    }
}
