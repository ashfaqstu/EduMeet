package com.example.edumeet;

import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import com.example.edumeet.Router;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.json.JSONObject;


import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

import static com.example.edumeet.App.getPrimaryStage;

public class LoginController implements Initializable {
    @FXML
    private Label g;
    @FXML
    private TextField userNameField;
    @FXML
    private PasswordField passField;
    @FXML
    private AnchorPane field;
    @FXML
    private TextField userPassField;
    @FXML
    private Circle connectButton;
    @FXML
    public void closeButtonClick(MouseEvent event) {
        System.out.println("Close button clicked");
        getPrimaryStage().close();
    }
 //Connect
    @FXML
    private TextField ipAddress;
    @FXML
    private void connectClicked(MouseEvent event) {
        System.out.println("Connect clicked");
    }

    @FXML
    public void setErrorMessage(String message) {
        g.setText(message);
    }
    //public void requestForgotPass() {
//        System.out.println("requestForgotPass");
//    }
    public String getUserName() {
        return userNameField.getText();
    }
    public String getPass() {
        return passField.getText();
    }
    @FXML
    public void loginKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            requestLogin(new ActionEvent());
        }
    }
    @FXML
    public void requestLogin(ActionEvent event) {
       // System.out.println(getUserName());
       // System.out.println(getPass());
//         Map<String, Object>map;
//         map = Map.of(
//                 "action", "login",
//                 "data", Map.of(
//                         "userId", getUserName(),
//                         "password", getPass()
//                 )
//         );
// System.out.println(map);
// JSONObject res =  SocketClient.retriever(map);

//         if(res.getString("status").equals("error")) {
//             field.setVisible(true);
//             setErrorMessage(res.getString("message"));
//             System.out.println(res.getString("message"));
//         }
//         else {
//             field.setVisible(false);
//             setErrorMessage("");
//             System.out.println("Login successful");
            
//             // Extract and store the session ID from the response
//             if (res.has("sessionId")) {
//                 SessionTracker.setSessionId(res.getString("sessionId"));
//             }
//         }
        String sessionId;
        try {
            ServerHandler.setServerIp(ipAddress.getText());
            sessionId = ServerHandler.loginUser(getUserName(), getPass());
            field.setVisible(false);
            
            setErrorMessage("");
            System.out.println("Session ID: " + sessionId);
            SessionTracker.setSessionId(sessionId);
            Router.routToCommon();
            // try {
            //     FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("common.fxml"));
            //     Parent root = fxmlLoader.load();
            //     Scene scene = new Scene(root);
            //     // Don't apply Login.css to the main application
            //     Stage primaryStage = App.getPrimaryStage();
            //     primaryStage.setScene(scene);
            //     primaryStage.show();

            // } catch (IOException e) {
            //     throw new RuntimeException(e);
            // }
        } catch (RuntimeException e) {
            System.out.println("Error setting session ID: " + e.getMessage());
            field.setVisible(true);
            setErrorMessage(e.getMessage());
            e.printStackTrace();
        }catch (CouldNotConnectToServer e) {
            System.out.println("Could not connect to server: " + e.getMessage());
            field.setVisible(true);
            setErrorMessage("Could not connect to server. Please try again later.");
        }

    }

         //System.out.println("Response: " + res.toString(4));

    @FXML
    public void routeSignUp() {
        Router.routToSignUp();
        // try {
        //     FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("signup.fxml"));
        //     Parent root = fxmlLoader.load();
        //     Scene scene = new Scene(root);
        //     Stage primaryStage = App.getPrimaryStage();
        //     primaryStage.setScene(scene);
        //     primaryStage.show();

        // } catch (IOException e) {
        //     throw new RuntimeException(e);
        // }
        System.out.println("routeSignUp");
    }
    public void test(){
        System.out.println(getUserName());
    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ipAddress.setText(ServerHandler.getServerIp());
        field.setVisible(false);


        Platform.runLater(() -> {

            TranslateTransition transition = new TranslateTransition(Duration.seconds(1.5), connectButton);
            transition.setFromY(-300);
            transition.setToY(0);
            transition.setInterpolator(Interpolator.EASE_IN);
            transition.play();


            ipAddress.setScaleX(0);

            // Adjust pivot: simulate left-anchored scaling
            ScaleTransition st = new ScaleTransition(Duration.seconds(0.5), ipAddress);
            st.setFromX(0);
            st.setToX(1);
            st.setInterpolator(Interpolator.EASE_OUT);
            st.play();
        });
    }


}
