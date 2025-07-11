package com.example.edumeet;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

public class LoginController implements Initializable {
    @FXML
    private Label g;
    @FXML
    private TextField userNameField;
    @FXML
    private TextField passField;
    @FXML
    private AnchorPane field;
    @FXML
    private TextField userPassField;
    @FXML
    public void setErrorMessage(String message) {
        g.setText(message);
    }
    public void requestForgotPass() {
        System.out.println("requestForgotPass");
    }
    public String getUserName() {
        return userNameField.getText();
    }
    public String getPass() {
        return passField.getText();
    }
    @FXML
    public void requestLogin(ActionEvent event) {
       // System.out.println(getUserName());
       // System.out.println(getPass());
        Map<String, Object>map;
        map = Map.of(
                "action", "login",
                "data", Map.of(
                        "userId", getUserName(),
                        "password", getPass()
                )
        );
        System.out.println(map);
        JSONObject res =  SocketClient.retriever(map);

        if(res.getString("status").equals("error")) {
            field.setVisible(true);
            setErrorMessage(res.getString("message"));
            System.out.println(res.getString("message"));
        }
        else {
            field.setVisible(false);
            setErrorMessage("");
            System.out.println("Login successful");
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("navigation.fxml"));
            try {
                Stage primaryStage = new Stage();
                Parent root = fxmlLoader.load();
                Scene scene = new Scene(root);
                scene.getStylesheets().add(getClass().getResource("/css/Login.css").toExternalForm());
                primaryStage.setTitle("EduMeet Application");
                primaryStage.setScene(scene);
                primaryStage.setResizable(false); // Disable window resizing
                //primaryStage.initStyle(StageStyle.UNDECORATED); // Remove window decorations
                primaryStage.show();


            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }

         //System.out.println("Response: " + res.toString(4));

    }
    public void routeSignUp() {
        System.out.println("routeSignUp");
    }
    public void test(){
        System.out.println(getUserName());
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        field.setVisible(false);
    }


}
