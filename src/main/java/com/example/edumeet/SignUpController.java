package com.example.edumeet;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import static com.example.edumeet.App.getPrimaryStage;

public class SignUpController implements javafx.fxml.Initializable {
    @FXML
    private TextField userNameField;
    @FXML
    private TextField nameField;
    @FXML
    private PasswordField passField;
    @FXML
    private PasswordField confirmField;
    @FXML
    private TextField emailField;
    @FXML
    private Label errMessage;
    @FXML
    private AnchorPane errPane;
    @FXML
    private TextField ipAddress;
    @FXML
    public void closeButtonClick(MouseEvent event) {
        System.out.println("Close button clicked");
        getPrimaryStage().close();
    }
    public void requestSignUp(ActionEvent event) {

        System.out.println("requestSignUp");
        if (!validateFields()) {
            // Proceed with sign-up logic
            System.out.println("Sign-up validation failed");
            return;
        } 

        String sessionId;
        try{
            ServerHandler.setServerIp(ipAddress.getText());
            sessionId = ServerHandler.registerUser(getUserName(), getName(), getEmail(), getPass());
            errPane.setVisible(false);
            SessionTracker.setSessionId(sessionId);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("common.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage primaryStage = App.getPrimaryStage();
            primaryStage.setScene(scene);
            primaryStage.show();

        }catch (RuntimeException e) {
            e.printStackTrace();
            errPane.setVisible(true);
            errMessage.setText(e.getMessage());
            return;
        }
        catch (IOException e) {
            e.printStackTrace();
            errMessage.setText("An error occurred while processing your request.");
            return;
        }catch (CouldNotConnectToServer e) {
            e.printStackTrace();
            errMessage.setText("Could not connect to server. Please try again later.");
            return;
        }
    }
    public String getUserName() {
        return userNameField.getText();
    }
    public String getName(){
        return nameField.getText();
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

    @FXML
    private void connectClicked(MouseEvent event) {
        System.out.println("Connect clicked");
    }
    
    @FXML
    public void routeLogin() {
        Router.routToLogin();
        // FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
        // try {
        //     Parent root = loader.load();
        //     Scene scene = new Scene(root);
        //     Stage primaryStage = App.getPrimaryStage();
        //     primaryStage.setScene(scene);
        //     primaryStage.show();
        // } catch (IOException e) {
        //     e.printStackTrace();
        // }
        System.out.println("routeLogin");
    }
    public boolean validateFields() {
        String userName = getUserName();
        String pass = getPass();
        String confirm = getConfirm();
        String email = getEmail();

        if (userName.isEmpty() || pass.isEmpty() || confirm.isEmpty() || email.isEmpty()) {
            System.out.println("All fields must be filled out.");
            errPane.setVisible(true);
            errMessage.setText("All fields must be filled out.");
            return false;
        }

        if (!pass.equals(confirm)) {
            System.out.println("Passwords do not match.");
            errPane.setVisible(true);
            errMessage.setText("Passwords do not match.");
            return false;
        }

        if(userName.length() < 3) {
            System.out.println("Username must be at least 3 characters long.");
            errPane.setVisible(true);
            errMessage.setText("Username must be at least 3 characters long.");
            return false;
        }

        if(userName.length() > 12) {
            System.out.println("Username must be at most 12 characters long.");
            errPane.setVisible(true);
            errMessage.setText("Username must be at most 12 characters long.");
            return false;
        }

        if(userName.contains(" ")) {
            System.out.println("Username cannot contain spaces.");
            errPane.setVisible(true);
            errMessage.setText("Username cannot contain spaces.");
            return false;
        }

        if (!email.contains("@")) {
            System.out.println("Invalid email address.");
            errPane.setVisible(true);
            errMessage.setText("Invalid email address.");
            return false;
        }

        return true;
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        errPane.setVisible(false);
        errMessage.setText("");
        ipAddress.setText(ServerHandler.getServerIp());
    }


}
