package com.example.edumeet;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.input.KeyCode;

import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;

import static com.example.edumeet.CommonController.commonMatrixDisplay;

public class AskController implements Initializable, AskHandling {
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
    void queryForAI(String in) throws IOException {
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
        AskTextGeneration resopnse = new AskTextGeneration(this,b);
        resopnse.start();


    }
    void queryForModel(String text){

        WebView webView = new WebView();
        webView.prefHeight(600);
        webView.prefWidth(800);
        webView.minHeight(600);
        webView.minWidth(800);
        AskModelController modelController = new AskModelController();
        modelController.initialize(webView, text);
        HBox node = new HBox();
        node.setPrefWidth(800);
        node.setPrefHeight(600);
        node.setMinWidth(800);
        node.setMinHeight(600);
        node.prefHeight(800);
        webView.addEventFilter(ScrollEvent.SCROLL, e -> {
            if (e.getDeltaY() == 0 && e.getDeltaX() == 0) return;
            double height   = scrollPaned.getContent().getBoundsInLocal().getHeight();
            double width    = scrollPaned.getContent().getBoundsInLocal().getWidth();
            double vDelta   = e.getDeltaY() / height;
            double hDelta   = e.getDeltaX() / width;


            scrollPaned.setVvalue(clamp(scrollPaned.getVvalue() - vDelta));
            scrollPaned.setHvalue(clamp(scrollPaned.getHvalue() - hDelta));
            e.consume();
        });
        disable();
        responseBox.getChildren().removeIf(child -> child instanceof HBox);
        node.getChildren().add(webView);
        responseBox.getChildren().add(node);
        scrollPaned.setVvalue(1);

    }
    private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    void promptedBoxImageInsert(String Text) throws IOException {
        FXMLLoader promptLoader = new FXMLLoader(getClass().getResource("prompt.fxml"));
        VBox node = promptLoader.load();
        enable();
        AskPromptController controller = promptLoader.getController();
        controller.setPromptedText(Text);
        responseBox.getChildren().add(node);
        scrollPaned.setVvalue(1);
    }

    public void responseBoxImageInsert(String Text) throws IOException, URISyntaxException {
        FXMLLoader promptLoader = new FXMLLoader(getClass().getResource("imageResponse.fxml"));
        VBox node = promptLoader.load();



        ImageResponseController controller = promptLoader.getController();
        //controller.redirectScroll(scrollPaned);
        controller.init(this);
        controller.setPromptedText(Text);
        responseBox.getChildren().add(node);
        scrollNodeToTop(scrollPaned, node);

    }

     void queryForImage(String in) throws URISyntaxException, IOException {
        promptedBoxImageInsert(in);
        responseBoxImageInsert(in);



    }



    @FXML
    void enterPressed(MouseEvent event) throws IOException, URISyntaxException {
        promptHandling();

    }

    @FXML
    void enterPressedKey(KeyEvent event) throws IOException, URISyntaxException {
        if(event.getCode() != KeyCode.ENTER) {
            return;
        }
        promptHandling();

    }

    private void promptHandling() throws IOException, URISyntaxException {
        if (!ifAsked) {
            String in= getIn();
            if(in.equals("") || getIn().isBlank()) {
                return;
            }
            if (!moved) {
                moveSearchBox();
                moved = true;
            }
            enable();
            if(mode==0)queryForAI(in);
            if(mode==1)queryForModel(in);
            if(mode==2){
                queryForImage(in);
            }


        }
    }

    @FXML
    private HBox loadContainer;
    public void disable(){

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
        addToResponseList("\nconvo "+Text);
        AskPromptController controller = promptLoader.getController();
        controller.setPromptedText(Text);
        responseBox.getChildren().add(node);
        scrollPaned.setVvalue(1);
    }

    public void responseBoxInsert(String Text) throws IOException {
        FXMLLoader promptLoader = new FXMLLoader(getClass().getResource("response.fxml"));
        VBox node = promptLoader.load();

        addToResponseList("convo "+Text);
        AskResponseController controller = promptLoader.getController();
        controller.redirectScroll(scrollPaned);
        controller.setPromptedText(Text);
        responseBox.getChildren().add(node);
        scrollNodeToTop(scrollPaned, node);
        disable();
    }
    public static void scrollNodeToTop(ScrollPane sp, Node node) {

        Platform.runLater(() -> {
            Bounds contentBounds  = sp.getContent().getLayoutBounds();
            Bounds viewportBounds = sp.getViewportBounds();
            Bounds nodeBounds     = node.getBoundsInParent();

            double contentHeight  = contentBounds.getHeight();
            double viewportHeight = viewportBounds.getHeight();
            double nodeTop        = nodeBounds.getMinY();


            double v = nodeTop / (contentHeight - viewportHeight);
            sp.setVvalue(Math.max(0, Math.min(1, v)));
        });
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
    int mode =0;
    @FXML
    private ImageView modeIcon;
   @FXML
   private void toggleMode(ScrollEvent event) {
       String text;
       if (event.getDeltaY() > 0) {
           mode = (mode + 1) % 3;


           System.out.println(mode);
       } else if (event.getDeltaY() < 0) {
           mode = (mode - 1 + 3) % 3;
           System.out.println(mode);
       }
       if(mode==2) {
           text= new String("Image");
           modeIcon.setImage(new Image(getClass().getResource("/images/imageMode2.png").toExternalForm()));
       } else if (mode == 1) {
           text= new String("Model");
           modeIcon.setImage(new Image(getClass().getResource("/images/3dView.png").toExternalForm()));
       } else {
           text= new String("AI");
           modeIcon.setImage(new Image(getClass().getResource("/images/ai.png").toExternalForm()));
       }
       commonMatrixDisplay.updateBannerText(text);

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
