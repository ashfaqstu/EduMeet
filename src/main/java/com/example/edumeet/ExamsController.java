package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.example.edumeet.models.*;


public class ExamsController implements Initializable {

    private CoursesEventHandler listener;
    private Course course;
    public void init(Course course, CoursesEventHandler listener, CommonController commonController) throws IOException {
        this.listener = listener;
        this.course= course;
        setCommonController(commonController);
        try {
            Course newcourse  = ServerHandler.getCourse(SessionTracker.getSessionId(),course.getCourseId());
            course = newcourse;
        } catch (UnauthorizedAccessException e) {
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            e.printStackTrace();
        }
        List<ExamScript> examScripts = course.getExamScriptList();
        for (ExamScript examScript : examScripts) {
            cardLoader(examScript);
        }
        setter();
    }
    //Data Management
    @FXML
    private Label CourseCode;
    @FXML
    private Label CourseName;
    private void setter() throws IOException {
        CourseCode.setText(course.getCourseCode());
        CourseName.setText(course.getCourseName());
    }

    //Event Handling
    @FXML
    private StackPane lessonsMainNode;
    @FXML
    public void backClicked() {
        listener.removeOverlayPane(lessonsMainNode);
    }
    @FXML
    private FlowPane examPane;
    private void cardLoader(ExamScript examScript) throws IOException {
        FXMLLoader examLoader = new FXMLLoader(getClass().getResource("examCards.fxml"));
        VBox node = examLoader.load();
        ExamCardConroller controller = examLoader.getController();
        controller.init(examScript, course, commonController);
        //LessonCardConroller controller = examLoader.getController();
        //controller.init(a, this);
        examPane.getChildren().add(node);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        

    }

    private CommonController commonController;
    public void setCommonController(CommonController commonController) {
        // This method can be used to set the common controller if needed
        // For example, if you want to access common methods or properties
        this.commonController = commonController;
    }
}
