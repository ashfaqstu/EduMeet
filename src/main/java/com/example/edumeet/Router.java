package com.example.edumeet;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.io.IOException;

import com.example.edumeet.models.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Router {
    static boolean isSet = false;
    public static void routToLogin() {

        SessionTracker.clearSession();
        FXMLLoader loader = new FXMLLoader(Router.class.getResource("login.fxml"));
        try {
            Rectangle rect= new Rectangle(1280  ,800);
            rect.setArcHeight(40);
            rect.setArcWidth(40);
            Parent root = loader.load();
            root.setClip(rect);
            Scene scene = new Scene(root);
            Stage primaryStage = App.getPrimaryStage();

            scene.setFill(Color.TRANSPARENT);





            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("routeLogin");
    }

    public static void routToSignUp() {
        FXMLLoader loader = new FXMLLoader(Router.class.getResource("signup.fxml"));
        try {
            isSet = true;
            Rectangle rect= new Rectangle(1280  ,800);
            rect.setArcHeight(40);
            rect.setArcWidth(40);
            Parent root = loader.load();
            root.setClip(rect);
            Scene scene = new Scene(root);
            Stage primaryStage = App.getPrimaryStage();
            primaryStage.setScene(scene);
            scene.setFill(Color.TRANSPARENT);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static boolean requestValidate() {
        try {
            User user = ServerHandler.getUser(SessionTracker.getSessionId());

        } catch (Exception e) {
            System.out.println("Unauthorized access, redirecting to login.");
            Router.routToLogin();
            return false;
        }
        return true;
    }

    public static void routToCommon() {
        if (!requestValidate())
            return;

        FXMLLoader loader = new FXMLLoader(Router.class.getResource("common.fxml"));
        try {
//            isSet = true;
            Stage primaryStage = App.getPrimaryStage();
            Rectangle rect= new Rectangle(1440,800);
            rect.setArcHeight(40);
            rect.setArcWidth(40);
            Parent root = loader.load();

            root.setClip(rect);
            Scene scene = new Scene(root);


            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            scene.setFill(Color.TRANSPARENT);
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}