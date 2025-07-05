package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CommonController implements Initializable {
    @FXML
    private AnchorPane dashboardPage;
    @FXML
    private AnchorPane askPage;
    @FXML
    private Label askButton;

    @FXML
    private Label chatsButton;

    @FXML
    private Label classroomButton;

    @FXML
    private Label coursesButton;

    @FXML
    private Label dashboarfButton;

    @FXML
    private ImageView idDropDown;

    @FXML
    private Label profileName;

    @FXML
    private Label scheduleButton;

    @FXML
    private TextField searchBar;

    @FXML
    private HBox chatsBox;
    @FXML
    private HBox askBox;
    @FXML
    private HBox classroomBox;
    @FXML
    private HBox coursesBox;
    @FXML
    private HBox dashboardBox;
    @FXML
    private HBox scheduleBox;
    @FXML
    private HBox currentBox;
    @FXML
    private BorderPane layout;
   public String getSearchText() {
       return searchBar.getText();


   }
    @FXML
    void askButtonClick(MouseEvent event) throws IOException {
       System.out.println("Ask button clicked");
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("ask.fxml"));
        try {
            SplitPane page=loader.load();
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    void chatsButtonClick(MouseEvent event) {
        System.out.println("Chats button clicked");
    }

    @FXML
    void classroomButtonClick(MouseEvent event) {
        System.out.println("Classroom button clicked");
    }

    private Course a ;
    @FXML
    void coursesButtonClick(MouseEvent event) {
        System.out.println("Courses button clicked");



        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("courses.fxml"));
        try {
            VBox page=loader.load();
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    void dashboardButtonClick(MouseEvent event) {
        System.out.println("Dashboard button clicked");
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("dashboard.fxml"));
        try {
            AnchorPane page=loader.load();
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void scheduleButtonClick(MouseEvent event) {
        System.out.println("Schedule button clicked");
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
       FXMLLoader loader = new FXMLLoader();

       loader.setLocation(getClass().getResource("dashboard.fxml"));
        try {
            AnchorPane page=loader.load();
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }
}
