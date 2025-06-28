package com.example.edumeet;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML
    private TextField userNameField;
    private TextField passField;
    private TextField userPassField;
    public void requestForgotPass() {
        System.out.println("requestForgotPass");
    }
    public String getUserName() {
        return userNameField.getText();
    }
    public String getPass() {
        return passField.getText();
    }

    public void requestLogin(ActionEvent event) {
        System.out.println("requestLogin");
    }
    public void routeSignUp() {
        System.out.println("routeSignUp");
    }
    public void test(){
        System.out.println(getUserName());
    }



}
