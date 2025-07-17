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
import java.util.ArrayList;
import java.util.ResourceBundle;

public class askController implements Initializable,askHandling {
    private ArrayList<String> responseList = new ArrayList<>();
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
    void query() throws IOException {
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

            String a="";
            for(String s: responseList) {
                a += s;

            }
            String b;
            if(responseList.size()!=0) b=in+ "\n the followings are past convo so do current prompt by reading the context but dont say the text to provide the context\n " + a;
            else b=in+"";
            //b += " \nTry to answer in short but if i say details then you will answer me in details and reply casusally";
            promptedBoxInsert(in);
            System.out.println(b);
            GenerateTextFromTextInput resopnse = new GenerateTextFromTextInput(this,b);
            resopnse.start();

        }

    }
     @FXML
    void enterPressed(MouseEvent event) throws IOException {
        query();
    }
    @FXML
    void enterPressedKey(KeyEvent event) throws IOException {
        if(event.getCode() != KeyCode.ENTER) {
            return;
        }
        query();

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
    private void addToResponseList(String text) {
        responseList.add(text);
        if (responseList.size() > 10) {
            responseList.remove(0);
        }
    }
void promptedBoxInsert(String Text) throws IOException {
        FXMLLoader promptLoader = new FXMLLoader(getClass().getResource("prompt.fxml"));
        VBox node = promptLoader.load();
        addToResponseList("convo "+Text);
        prompt controller = promptLoader.getController();
        controller.setPromptedText(Text);
        responseBox.getChildren().add(node);
        scrollPaned.setVvalue(1);
    }

    public void responseBoxInsert(String Text) throws IOException {
        FXMLLoader promptLoader = new FXMLLoader(getClass().getResource("response.fxml"));
        VBox node = promptLoader.load();

        addToResponseList("convo "+Text);
        response controller = promptLoader.getController();
        controller.redirectScroll(scrollPaned);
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
