package com.example.edumeet;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import com.example.edumeet.conference.StudentUIController;
import com.example.edumeet.conference.TeacherUIController;
import java.io.IOException;

public class ClassRoomController {
        @FXML
        private void teacherClick() throws IOException {
            Stage stage = new Stage();
            stage.setTitle("Teacher's Classroom");
            stage.setResizable(false);
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("classRoomTeacher.fxml"));
            Parent root = fxmlLoader.load();
            Scene scene = new Scene(root);
            stage.setOnCloseRequest((event) -> {
                TeacherUIController controller= fxmlLoader.getController();
                controller.leaveAction();
            });
            stage.setScene(scene);
            stage.show();
        }
        @FXML
    private void studentClick() throws IOException {
        Stage stage = new Stage();
        stage.setTitle("Students's Classroom");
        stage.setResizable(false);
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("classRoomStudent.fxml"));
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root);

        stage.setOnCloseRequest((event) -> {
            StudentUIController controller= fxmlLoader.getController();
            controller.leaveAction();
        });
        stage.setScene(scene);
        stage.show();
    }

}
