package com.example.edumeet;

import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.PrintWriter;
import java.net.Socket;

public class Receiver extends Application {

    public static PrintWriter writer;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException  {

        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Receiver.fxml"));

        Parent root = fxmlLoader.load();


        Scene scene = new Scene(root);

        primaryStage.setTitle("EduMeet Receiver");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);


        primaryStage.show();
    }


}
