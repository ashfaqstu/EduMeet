package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.example.edumeet.models.*;

public class CoursesController implements Initializable, CoursesEventHandler {
    // Lessons Management
    @FXML
    private Label allCoursesButton,myCoursesButton;
    @FXML
    private StackPane coursesOverlayPane;
    @FXML
    private ImageView animatedBackground;

    @Override
    public void onLessonSelected(Course course) throws IOException {
        FXMLLoader lessonLoader = new FXMLLoader(getClass().getResource("lessons.fxml"));
        StackPane node = lessonLoader.load();
        LessonsController controller = lessonLoader.getController();
        controller.init(course, this);
        coursesOverlayPane.getChildren().add(node);

    }

    // Exam Management
    @Override
    public void onExamSelected(Course course) throws IOException {
        FXMLLoader examLoader = new FXMLLoader(getClass().getResource("exams.fxml"));
        StackPane node = examLoader.load();
        ExamsController controller = examLoader.getController();
        controller.init(course, this, commonController);
        coursesOverlayPane.getChildren().add(node);
    }

    
    @Override
    public void removeOverlayPane(StackPane pane) {
        coursesOverlayPane.getChildren().remove(pane);
    }

    // Card Loader
    private void cardLoader(Course a, double i) throws IOException {
        FXMLLoader coursesLoader = new FXMLLoader(getClass().getResource("coursesCard.fxml"));
        StackPane node = coursesLoader.load();

        CoursesCardController controller = coursesLoader.getController();
        controller.init(a, i, this);
        coursesContainer.getChildren().add(node);
    }
    //All courses card Loader
    private void cardAllLoader(Course a, double i) throws IOException {
        FXMLLoader coursesLoader = new FXMLLoader(getClass().getResource("coursesCardAll.fxml"));
        StackPane node = coursesLoader.load();

        CoursesCardAllController controller = coursesLoader.getController();
        controller.init(a, i, this);
        coursesContainer.getChildren().add(node);
    }

    @FXML
    private FlowPane coursesContainer;



    @FXML
    private void myCoursesClicked(){
        myCoursesButton.setStyle(" -fx-text-fill: #f4c7ff");
        allCoursesButton.setStyle(" -fx-text-fill: #635673");
        String sessionId = SessionTracker.getSessionId();
        System.out.println(sessionId);
        if(!Router.requestValidate()) {
            return;
        }
        List<Course> courses;
        try{
            System.out.println("Fetching courses for session ID: " + sessionId);
            courses = ServerHandler.getMyCourses(sessionId);
        }catch(UnauthorizedAccessException e){
            System.out.println("Unauthorized access. Please log in again.");
            Router.routToLogin();
            return;
            
        } catch (RuntimeException e) {
            Router.routToLogin();
            System.out.println("Error fetching courses: " + e.getMessage());
            return;
        }catch (CouldNotConnectToServer e) {
            System.out.println("Could not connect to server: " + e.getMessage());
            Router.routToLogin();
            return;
        }
        try {
            System.out.println(courses.size() + " courses found.");
            coursesContainer.getChildren().clear();
            for (Course course : courses) {
                try{

                    cardLoader(course, 0.5);
                }catch (IOException e) {
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Error loading course cards", e);
        }
    }


    @FXML
    private void allCoursesClicked(){
        allCoursesButton.setStyle(" -fx-text-fill: #f4c7ff ");
        myCoursesButton.setStyle(" -fx-text-fill: #635673");
        String sessionId = SessionTracker.getSessionId();
        System.out.println(sessionId);
        if(!Router.requestValidate()) {
            return;
        }
        List<Course> courses;
        try{
            System.out.println("Fetching courses for session ID: " + sessionId);
            courses = ServerHandler.getAllCourses(sessionId);
        }catch(UnauthorizedAccessException e){
            System.out.println("Unauthorized access. Please log in again.");
            Router.routToLogin();
            return;
            
        } catch (RuntimeException e) {
            Router.routToLogin();
            System.out.println("Error fetching courses: " + e.getMessage());
            return;
        }catch (CouldNotConnectToServer e) {
            System.out.println("Could not connect to server: " + e.getMessage());
            Router.routToLogin();
            return;
        }
        try {
            System.out.println(courses.size() + " courses found.");
            coursesContainer.getChildren().clear();
            for (Course course : courses) {
                try{

                    cardAllLoader(course, 0.5);
                }catch (IOException e) {
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Error loading course cards", e);
        }
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //stylize
        allCoursesButton.setStyle(" -fx-text-fill: #635673");

        Image gifImage= new Image(App.class.getResourceAsStream("/images/roundGif.gif"));
        animatedBackground.setImage(gifImage);

        String sessionId = SessionTracker.getSessionId();
        System.out.println(sessionId);
        // if (sessionId == null) {
        //     try {
        //         javafx.scene.Parent loginPane = FXMLLoader.load(getClass().getResource("login.fxml"));
        //         Scene scene = new Scene(loginPane);
        //         // Apply the login stylesheet if needed
        //         // scene.getStylesheets().add(getClass().getResource("/css/Login.css").toExternalForm());
        //         getPrimaryStage().setScene(scene);
        //         getPrimaryStage().show();
                
        //     } catch (IOException ie) {
        //         throw new RuntimeException("Unable to load login page", ie);
        //     }
        //     return;
        // }
        if(!Router.requestValidate()) {
            return;
        }
        List<Course> courses;
        try{
            System.out.println("Fetching courses for session ID: " + sessionId);
            courses = ServerHandler.getMyCourses(sessionId);
        }catch(UnauthorizedAccessException e){
            System.out.println("Unauthorized access. Please log in again.");
            // Clear the invalid session
            // SessionTracker.clearSession();
            // FXMLLoader loader = new FXMLLoader(getClass().getResource("login.fxml"));
            // try {
            //     Parent root = loader.load();
            //     Scene scene = new Scene(root);
            //     Stage primaryStage = App.getPrimaryStage();
            //     primaryStage.setScene(scene);
            //     primaryStage.show();
            // } catch (IOException ex) {
            //     ex.printStackTrace();
            // }

            Router.routToLogin();
            return;
            
        } catch (RuntimeException e) {
            Router.routToLogin();
            System.out.println("Error fetching courses: " + e.getMessage());
            return;
        }catch (CouldNotConnectToServer e) {
            System.out.println("Could not connect to server: " + e.getMessage());
            Router.routToLogin();
            return;
        }

        
        Course a = new Course("Sessional", "CSE 106", "FEB", "2025");
        Course b = new Course("Sessional", "CSE 107", "MAR", "2025");
        Course c = new Course("Sessional", "CSE 108", "APR", "2025");
        Course d = new Course("Sessional", "CSE 109", "APR", "2025");

        // If you want to keep only the first course in the list:
        // courses = new ArrayList<Course>();
        // courses.add(ServerHandler.getAllCourses(sessionId).get(0));

        try {

            // cardLoader(a, 0.5);
            // cardLoader(b, 0.6);
            // cardLoader(c, 0.7);
            // cardLoader(d, 0.8);
            // cardLoader(a, 0.5);
            // cardLoader(b, 0.6);
            // cardLoader(c, 0.7);
            // cardLoader(d, 0.8);
            // cardLoader(a, 0.5);
            // cardLoader(b, 0.6);
            // cardLoader(c, 0.7);
            // cardLoader(d, 0.8);
            // cardLoader(a, 0.5);
            // cardLoader(b, 0.6);
            // cardLoader(c, 0.7);
            // cardLoader(d, 0.8);

            System.out.println(courses.size() + " courses found.");
            for (Course course : courses) {
                try{

                    cardLoader(course, 0.5);
                }catch (IOException e) {
                    e.printStackTrace();
                }
            }
            // cardLoader(a, 0.5);
            // cardLoader(b, 0.6);
            // cardLoader(c, 0.7);
            // cardLoader(d, 0.8);


        } catch (Exception e) {
            throw new RuntimeException("Error loading course cards", e);
        }
    }


    private CommonController commonController;
    public void setCommonController(CommonController commonController) {
        // This method can be used to set the common controller if needed
        // For example, if you want to access common methods or properties
        this.commonController = commonController;
    }

}
