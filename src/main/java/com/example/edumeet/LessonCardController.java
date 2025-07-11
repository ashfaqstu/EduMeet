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
    @FXML
    private Label lessonName;
    @FXML
    private Text lessonSummary;

    private Lesson lesson;
    @FXML
    private void dropDownClicked(MouseEvent event) {
        if(!dropBox.isVisible()) {
            if(lesson.getLessonContent() != null) {
                lessonSummary.setText(lesson.getLessonContent());
            } else {
                try{
                    if(!Router.requestValidate()){
                        return;
                    }
                    lesson = ServerHandler.getLesson(SessionTracker.getSessionId(), lesson.getLessonId());
                    lessonSummary.setText(lesson.getLessonContent());

                } catch (Exception e) {
                    lessonSummary.setText("No content available");
                    e.printStackTrace();
                }
            }
            dropBox.setVisible(true);
            
            dropBox.setManaged(true);
        } else {
            dropBox.setVisible(false);
            dropBox.setManaged(false);
        }
        // dropBox.setVisible(!dropBox.isVisible());
        // dropBox.setManaged(!dropBox.isManaged());
        System.out.println("clicked");
    }
    public void init(Lesson lesson){
        this.lesson = lesson;
        setter();
    }
    private void setter(){
        //set the lesson from course
        lessonName.setText(lesson.getLessonName());
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dropBox.setVisible(false);
        dropBox.setManaged(false);
    }
}
