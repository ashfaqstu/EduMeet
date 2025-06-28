package com.example.edumeet;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.scene.control.TextField;

public class SignUpController {
    @FXML
    private TextField userNameField;
    private TextField passField;
    private TextField confirmField;
    private TextField emailField;

    public void requestSignUp(ActionEvent event) {
        System.out.println("requestSignUp");
    }
    public String getUserName() {
        return userNameField.getText();
    }
    public String getPass() {
        return passField.getText();
    }
    public String getConfirm() {
        return confirmField.getText();
    }
    public String getEmail() {
        return emailField.getText();
    }
    public void routeLogin() {
        System.out.println("routeLogin");
    }
    public boolean validateFields() {
        String userName = getUserName();
        String pass = getPass();
        String confirm = getConfirm();
        String email = getEmail();

        if (userName.isEmpty() || pass.isEmpty() || confirm.isEmpty() || email.isEmpty()) {
            System.out.println("All fields must be filled out.");
            return false;
        }

        if (!pass.equals(confirm)) {
            System.out.println("Passwords do not match.");
            return false;
        }

        if (!email.contains("@")) {
            System.out.println("Invalid email address.");
            return false;
        }

        return true;
    }


}
