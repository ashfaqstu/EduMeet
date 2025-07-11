package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.input.KeyCode;

import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class askController implements Initializable,askHandling {

    private boolean ifAsked;
    private boolean moved = false;
    @FXML
    private VBox responseBox;
    @FXML
    private TextField searchTextInputbar;
    @FXML
    private ScrollPane scrollPaned;
    private String getIn() {
        try {
            String s= searchTextInputbar.getText().trim();
            return s;
        } catch (Exception e) {
            System.out.println(e);
            return "";
        }

    }

    @FXML
    void enterPressed(MouseEvent event) throws IOException {
        if (ifAsked == false) {
            String in= getIn();
             if(in.equals("") || getIn().isBlank()) {
                return;
             }
            if (moved == false) {
                moveSearchBox();
                moved = true;
            }
            enable();
            promptedBoxInsert(in);
            GenerateTextFromTextInput resopnse = new GenerateTextFromTextInput(this,in);
            resopnse.start();

        }

    }
    @FXML
    void enterPressedKey(KeyEvent event) throws IOException {
        if(event.getCode() != KeyCode.ENTER) {
            return;
        }
        if (ifAsked == false) {
            String in= getIn();
            if(in.equals("") || getIn().isBlank()) {
                return;
            }
            if (moved == false) {
                moveSearchBox();
                moved = true;
            }
            promptedBoxInsert(in);
            enable();
            GenerateTextFromTextInput response = new GenerateTextFromTextInput(this,in);
            response.start();

        }

    }
    @FXML
    private HBox loadContainer;
    private void disable(){

        loadContainer.setVisible(false);
        loadContainer.setManaged(false);
        ifAsked = false;
    }
    private void enable(){
        searchTextInputbar.setText("");
        loadContainer.setVisible(true);
        loadContainer.setManaged(true);
        ifAsked = true;
    }

    void promptedBoxInsert(String Text) throws IOException {
        FXMLLoader promptLoader = new FXMLLoader(getClass().getResource("prompt.fxml"));
        VBox node = promptLoader.load();

        prompt controller = promptLoader.getController();
        controller.setPromptedText(Text);
        responseBox.getChildren().add(node);
        scrollPaned.setVvalue(1);
    }

    public void responseBoxInsert(String Text) throws IOException {
        FXMLLoader promptLoader = new FXMLLoader(getClass().getResource("response.fxml"));
        VBox node = promptLoader.load();

        response controller = promptLoader.getController();
        controller.setPromptedText(Text);
        responseBox.getChildren().add(node);
        scrollPaned.setVvalue(1);
        disable();
    }

    private int afterh = 104;
    @FXML

    private AnchorPane anchorSearch;

    private void moveSearchBox() {
        javafx.animation.Timeline timeline = new javafx.animation.Timeline();
        javafx.animation.KeyValue keyValue = new javafx.animation.KeyValue(anchorSearch.prefHeightProperty(), afterh);
        javafx.animation.KeyFrame keyFrame = new javafx.animation.KeyFrame(javafx.util.Duration.millis(300), keyValue);
        timeline.getKeyFrames().add(keyFrame);
        timeline.play();
    }
    @FXML
    private ImageView load;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        ifAsked = false;

        Image gifImage = new Image(getClass().getResource("/images/load.gif").toExternalForm());
        // Image gifImage = new Image("D:\\Javafx\\f\\EduMeet\\src\\main\\resources\\images\\load.gif");

        load.setImage(gifImage);
        disable();
    }
}
