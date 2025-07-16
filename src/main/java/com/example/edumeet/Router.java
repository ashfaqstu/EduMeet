package com.example.edumeet;

import java.io.IOException;

import com.example.edumeet.models.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class Router {
    public static void routToLogin() {
        SessionTracker.clearSession();
        FXMLLoader loader = new FXMLLoader(Router.class.getResource("login.fxml"));
        try {
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage primaryStage = App.getPrimaryStage();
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
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage primaryStage = App.getPrimaryStage();
            primaryStage.setScene(scene);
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
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage primaryStage = App.getPrimaryStage();
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}