package com.example.edumeet;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;

import java.io.IOException;
import java.net.URL;
import javafx.util.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.example.edumeet.models.*;
import javafx.scene.shape.Rectangle;

import static com.example.edumeet.App.getPrimaryStage;

public class CommonController implements Initializable {

    //Page Management

    @FXML
    void chatsButtonClick(MouseEvent event) {
        System.out.println("Chats button clicked");
        sidebarBoxSet("chats");
    }
    @FXML
    void askButtonClick(MouseEvent event) throws IOException {

        System.out.println("Ask button clicked");
        sidebarBoxSet("ask");
        CommonMatrixDisplay.currentPage="ask";
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("ask.fxml"));
        try {
            StackPane page=loader.load();
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
//    @FXML
//    void classroomButtonClick(MouseEvent event) {
//        System.out.println("Classroom button clicked");
//        sidebarBoxSet("classroom");
//
//        FXMLLoader loader = new FXMLLoader();
//        loader.setLocation(getClass().getResource("classroom.fxml"));
//        try {
//            StackPane page=loader.load();
//            layout.setCenter(page);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
    @FXML
    void classesButtonClick(MouseEvent event) {
        System.out.println("Classes button clicked");
        sidebarBoxSet("classes");
        CommonMatrixDisplay.currentPage="classes";
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("classes.fxml"));
        try {
            VBox page=loader.load();
            ClassesController classesController = loader.getController();
            // classesController.setCommonController(this); // Set the common controller reference
            classesController.init(this);
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Course a ;
    @FXML
    void coursesButtonClick(MouseEvent event) {
        System.out.println("Courses button clicked");
        sidebarBoxSet("courses");
        CommonMatrixDisplay.currentPage="courses";

        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("courses.fxml"));
        try {
            StackPane page=loader.load();
            CoursesController coursesController = loader.getController();
            coursesController.setCommonController(this); // Set the common controller reference
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    void ideButtonClicked(MouseEvent event) {
//        FXMLLoader loader = new FXMLLoader(getClass().getResource("ide_layout.fxml"));
//        Scene scene = new Scene(loader.load());
//        primaryStage.setScene(scene);
//        primaryStage.setTitle("Retro CRT IDE");
//        primaryStage.show();

        System.out.println("ide button clicked");
        CommonMatrixDisplay.currentPage="ide";
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("ide_layout.fxml"));
        sidebarBoxSet("ide");
        try {
            BorderPane page=loader.load();
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    void scheduleButtonClick(MouseEvent event) {
        System.out.println("Schedule button clicked");
        sidebarBoxSet("schedule");
        CommonMatrixDisplay.currentPage="schedule";
        FXMLLoader loader = new FXMLLoader(getClass().getResource("schedule.fxml"));
        try {
            VBox page = loader.load();

            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @FXML
    void teacherButtonClick(MouseEvent event) {
        System.out.println("teacher button clicked");
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("teacherPanel.fxml"));
        try {
            BorderPane page=loader.load();
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        sidebarBoxSet("teacher");
    }
    @FXML
    void forumButtonClick(MouseEvent event) {
        CommonMatrixDisplay.currentPage="forum";
        System.out.println("forum button clicked");
        getLayout().setCenter(getForumPanel());
        sidebarBoxSet("forum");
    }
    @FXML
    void ariseButtonClicked(MouseEvent event) {
        AnimatedClipWindow a= new AnimatedClipWindow();
        Thread b= new Thread(a::run);
        b.start();
    }



    //helper loader
    public Pane getForumPanel() {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("forumPanel.fxml"));
        try {
            Pane page=loader.load();
            ForumPanelController forumPanelController = loader.getController();
            forumPanelController.setCommonController(this);
            return page;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //UI Management

    @FXML
    private TextField searchBar;
    @FXML
    private Label profileName;
    @FXML
    private MenuItem logoutButton;
    @FXML
    private HBox chatsBox;
    @FXML
    private HBox askBox;
    @FXML
    private HBox classesBox;
    @FXML
    private HBox classroomBox;
    @FXML
    private HBox coursesBox;
    @FXML
    private HBox ideBox;
    @FXML
    private HBox scheduleBox;
    @FXML
    private HBox teacherBox;
    @FXML
    private HBox forumBox;

    @FXML
    private HBox currentBox;
    @FXML
    private BorderPane layout;
    public String getSearchText() {
        return searchBar.getText();

    }
    //In the sidebar, the box that is currently selected will have a different style class
    public void sidebarBoxSet(String text) {
        List<HBox> sidebarBoxes = List.of(coursesBox, askBox, classesBox, ideBox, scheduleBox, teacherBox, forumBox);
        for (HBox box : sidebarBoxes) {
            box.getStyleClass().remove("sidebarcontainer");

        }
        if(text.equals("courses")) {
            coursesBox.getStyleClass().add("sidebarcontainer");
        }
        if(text.equals("ask")) {
            askBox.getStyleClass().add("sidebarcontainer");
        }
        if(text.equals("chats")) {
            chatsBox.getStyleClass().add("sidebarcontainer");
        }
        if(text.equals("classes")) {
            classesBox.getStyleClass().add("sidebarcontainer");
        }

        if(text.equals("ide")) {
            ideBox.getStyleClass().add("sidebarcontainer");
        }
        if(text.equals("schedule")) {
            scheduleBox.getStyleClass().add("sidebarcontainer");
        }
        if(text.equals("teacher")) {
            teacherBox.getStyleClass().add("sidebarcontainer");
        }
        if(text.equals("forum")) {
            forumBox.getStyleClass().add("sidebarcontainer");
        }


    }

    // Window Management
    @FXML
    public void closeButtonClick(MouseEvent event) {
        System.out.println("Close button clicked");
        getPrimaryStage().close();
    }

    @FXML
    void minimiseButtonClick(MouseEvent event) {
        System.out.println("Minimise button clicked");

        // Apply the scaling transition
        javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(200), layout);
        st.setToX(0.8);
        st.setToY(0.8);
        st.setAutoReverse(true);
        st.setCycleCount(2);

        // After the scaling transition finishes, minimize the stage and reset scale
        st.setOnFinished(e -> {
            getPrimaryStage().setIconified(true);
            layout.setScaleX(1.0); // Reset scale
            layout.setScaleY(1.0); // Reset scale
        });

        st.play();
    }
    @FXML
    private void handleMousePressed(MouseEvent event) {
        {
            App.xOffset = event.getScreenX() - getPrimaryStage().getX();
            App.yOffset = event.getScreenY() - getPrimaryStage().getY();
            System.out.println("Mouse pressed at: " + event.getScreenX() + ", " + event.getScreenY());
        }
    }

    // Mouse dragged event to move the stage
    @FXML
    private void handleMouseDragged(MouseEvent event) {

        {
            getPrimaryStage().setX(event.getScreenX() - App.xOffset);
            getPrimaryStage().setY(event.getScreenY() - App.yOffset);
        }
    }

    @FXML
    private void logoutButtonClick(ActionEvent event) {
        System.out.println("Logout button clicked");
        try {
            Router.routToLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private ImageView banner;
    @FXML
    Label askButton;
//    @FXML
//    Label chatsButton;
    @FXML
    Label classesButton;
    @FXML
    Label classroomButton;
    @FXML
    Label coursesButton;
    @FXML
    Label ideButton;
    @FXML
    Label scheduleButton;
    @FXML
    Label teacherButton;
    @FXML
    Label forumButton;
    @FXML
    VBox sideBar;
    ArrayList<Label> labels ;

    // This method is called when the sidebar is hovered over to expand it
    // @FXML
    // void sideBarEnter(MouseEvent event) {
    //     sideBar.setPrefWidth(192);
    //     coursesBox.getChildren().add(coursesButton);
    //     askBox.getChildren().add(askButton);
    //     chatsBox.getChildren().add(chatsButton);
    //     classesBox.getChildren().add(classesButton);
    //     classroomBox.getChildren().add(classroomButton);
    //     dashboardBox.getChildren().add(dashboardButton);
    //     scheduleBox.getChildren().add(scheduleButton);
    //     teacherBox.getChildren().add(teacherButton);
    //     forumBox.getChildren().add(forumButton);

    // }
    

    
    
    // @FXML
    // void sideBarExit(MouseEvent event) {
    //     sideBar.setPrefWidth(57);
    //     coursesBox.getChildren().remove(coursesButton);
    //     askBox.getChildren().remove(askButton);
    //     chatsBox.getChildren().remove(chatsButton);
    //     classesBox.getChildren().remove(classesButton);
    //     classroomBox.getChildren().remove(classroomButton);
    //     dashboardBox.getChildren().remove(dashboardButton);
    //     scheduleBox.getChildren().remove(scheduleButton);
    //     teacherBox.getChildren().remove(teacherButton);
    //     forumBox.getChildren().remove(forumButton);


    // }


    @FXML
    void sideBarEnter(MouseEvent event) {
        animateWidth(sideBar, sideBar.getPrefWidth(), 192);


        if (!coursesBox.getChildren().contains(coursesButton)) {
            coursesBox.getChildren().add(coursesButton);
            askBox.getChildren().add(askButton);
           // chatsBox.getChildren().add(chatsButton);
            classesBox.getChildren().add(classesButton);
           // classroomBox.getChildren().add(classroomButton);
            ideBox.getChildren().add(ideButton);
            scheduleBox.getChildren().add(scheduleButton);
            teacherBox.getChildren().add(teacherButton);
            forumBox.getChildren().add(forumButton);
        }
    }

    @FXML
    void sideBarExit(MouseEvent event) {
        animateWidth(sideBar, sideBar.getPrefWidth(), 57);

        // Remove buttons after animation ends
        PauseTransition pause = new PauseTransition(Duration.millis(200));
        pause.setOnFinished(e -> {
            coursesBox.getChildren().remove(coursesButton);
            askBox.getChildren().remove(askButton);
            //chatsBox.getChildren().remove(chatsButton);
            classesBox.getChildren().remove(classesButton);
           // classroomBox.getChildren().remove(classroomButton);
            ideBox.getChildren().remove(ideButton);
            scheduleBox.getChildren().remove(scheduleButton);
            teacherBox.getChildren().remove(teacherButton);
            forumBox.getChildren().remove(forumButton);
        });
        pause.play();
    }


    private void animateWidth(Region region, double fromWidth, double toWidth) {
        KeyValue kv = new KeyValue(region.prefWidthProperty(), toWidth);
        KeyFrame kf = new KeyFrame(Duration.millis(200), kv);
        Timeline timeline = new Timeline(kf);
        region.setPrefWidth(fromWidth);  // Ensure it starts from current width
        timeline.play();
    }




    //MatrixDisplay
    @FXML private TextField inputField;  // The text field to accept user input
    public static CommonMatrixDisplay commonMatrixDisplay;
    @FXML private HBox matrixDisplay; // The rectangle representing the dot matrix display

    private void handleTextInput(String text) {
        commonMatrixDisplay.updateBannerText(text);  // Send the text to DotMatrixDinoController for display
        
//        if(text.equals("")) {
//            Stage stage = new Stage();
//            Image image = new Image("D:\\Javafx\\new\\src\\main\\resources\\images\\falling.gif");
//            ImageView imageView = new ImageView(image);
//            Parent root = new StackPane(imageView);
//            Scene scene = new Scene(root);
//            stage.setScene(scene);
//            stage.setTitle("Gwendoline's Falling");
//            stage.setResizable(false);
//            stage.show();
//
//        }
    }
    static boolean flag = false;
    @FXML
    private void inputRealTime(KeyEvent e){
        if(!flag)
        handleTextInput(inputField.getText());
    }
    @FXML
    private void commandSetter(KeyEvent e){
        if(e.getCode() == KeyCode.ENTER){
            flag = true;

            System.out.println("Enter command");
            boolean isSuccess = false;
            if(inputField.getText().startsWith("/maketeacher ")) {
                String username = inputField.getText().substring(13).trim();
                try {
                    ServerHandler.changeUserRole(SessionTracker.getSessionId(), username, "teacher");
                    isSuccess = true;
                    inputField.setText("");
                }catch (UnauthorizedAccessException ex) {
                    Router.routToLogin();
                    ex.printStackTrace();
                } catch (RuntimeException ex) {
                    ex.printStackTrace();
                } catch (CouldNotConnectToServer ex) {
                    Router.routToLogin();
                    ex.printStackTrace();
                }
            }
            else if(inputField.getText().startsWith("/makestudent ")) {
                String username = inputField.getText().substring(13).trim();
                try {
                    ServerHandler.changeUserRole(SessionTracker.getSessionId(), username, "student");
                    isSuccess = true;
                    inputField.setText("");
                }catch (UnauthorizedAccessException ex) {
                    Router.routToLogin();
                    ex.printStackTrace();
                } catch (RuntimeException ex) {
                    ex.printStackTrace();
                } catch (CouldNotConnectToServer ex) {
                    Router.routToLogin();
                    ex.printStackTrace();
                }
            }
            new Thread(()->{
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ex) {
                    throw new RuntimeException(ex);
                }
                flag=false;}).start();

            if(isSuccess) {
                handleTextInput("Success");
            }
            else{
                handleTextInput("Failed");
            }
        }
    }
    @FXML
    private StackPane Top;

    public BorderPane getLayout() {
        return layout;
    }

       

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try{
            Router.requestValidate();
            String sessionId = SessionTracker.getSessionId();
            String name = ServerHandler.getUser(sessionId).getName();
            profileName.setText(name);
        }catch (Exception e) {
            e.printStackTrace();
            profileName.setText("Guest");
        }
        //clipping the layout to a rectangle with rounded corners
        Rectangle clip = new Rectangle(layout.getLayoutX(), layout.getLayoutY(), 1440, 800);
        System.out.println(layout.getWidth()+" "+layout.getHeight());
        clip.setArcWidth(40);
        clip.setArcHeight(40);
        layout.setStyle("-fx-background-color: transparent;");
        Top.setStyle("-fx-fill: transparent;");
        //layout.setClip(clip);
       // sideBar.setEffect(null);
        commonMatrixDisplay = new CommonMatrixDisplay();
        matrixDisplay.getChildren().add(commonMatrixDisplay.getCanvas());
        inputField.setOnAction(e -> handleTextInput(inputField.getText()));


        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("courses.fxml"));

        try {
            StackPane page=loader.load();
            CoursesController coursesController = loader.getController();
            coursesController.setCommonController(this);
            
            layout.setCenter(page);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }







        //setting the default sidebar box
        sideBar.setPrefWidth(57);
        coursesBox.getChildren().remove(coursesButton);
        askBox.getChildren().remove(askButton);
        //chatsBox.getChildren().remove(chatsButton);
        classesBox.getChildren().remove(classesButton);
       // classroomBox.getChildren().remove(classroomButton);
        ideBox.getChildren().remove(ideButton);
        scheduleBox.getChildren().remove(scheduleButton);
        teacherBox.getChildren().remove(teacherButton);
        forumBox.getChildren().remove(forumButton);

        Thread timer = new Thread(()->{
            while(true){ LocalDateTime now = LocalDateTime.now();

                if(!flag)handleTextInput(String.format("%02d:%02d", now.getHour(), now.getMinute()));
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException ignored) {

                }
            }


        });
        timer.setDaemon(true);
        if(!App.allThreads.containsKey("timethread")) {
            App.allThreads.put("timethread", new ArrayList<>());
        }
        App.allThreads.get("timethread").add(timer);
        timer.start();
        // if user is not teacher or admin, hide the teacher box
        try {
            if(!Router.requestValidate()) {
                return;
            }
            User user = ServerHandler.getUser(SessionTracker.getSessionId());
            if(user.getRole().equalsIgnoreCase("teacher") || user.getRole().equalsIgnoreCase("admin")) {
                teacherBox.setVisible(true);
                teacherBox.setManaged(true);
            } else {
                teacherBox.setVisible(false);
                teacherBox.setManaged(false);
            }
        } catch (Exception e) {
            if(e instanceof UnauthorizedAccessException) {
                Router.routToLogin();
                return;
            }
            e.printStackTrace();
        }

    }
}
