package com.example.edumeet;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.almasb.fxgl.net.Server;
import com.example.edumeet.models.Course;
import com.example.edumeet.models.EnrollRequest;
import com.example.edumeet.models.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;

public class TeacherEnrollRequestsController implements Initializable{
    @FXML
    private VBox requestsContainer;

    @FXML
    private Pane noRequestFoundLayer;

    private int requestCount = 0;

    TeacherPanelController parentController;
    void setParentController(TeacherPanelController parentController) {
        // Set the parent controller if needed for further interactions
        this.parentController = parentController;
    }

    class EnrollRequestInner{
        EnrollRequest enrollRequest;
        Pane enrollReqPane;

        EnrollRequestInner(EnrollRequest enrollRequest){
            this.enrollRequest = enrollRequest;
        }

        void addEnrollRequest(){
            try {
                
                enrollReqPane = FXMLLoader.load(getClass().getResource("teacherEnrollRequestComponent.fxml"));
                Label reqUserId = (Label) enrollReqPane.lookup("#reqUserId");
                Label reqName = (Label) enrollReqPane.lookup("#reqName");
                Label reqCourse = (Label) enrollReqPane.lookup("#reqCourse");
                Label reqCourseTitle = (Label) enrollReqPane.lookup("#reqCourseTitle");
                Label requestedAt = (Label) enrollReqPane.lookup("#requestedAt");
                if (reqUserId != null && reqName != null && reqCourse != null && reqCourseTitle != null && requestedAt != null) {
                    User user = enrollRequest.getUser();
                    Course course = enrollRequest.getCourse();
                    String courseInfo = course.getCourseCode() + " (" + course.getCourseMonth() + ", " + course.getCourseYear() + ")";
                
                    reqUserId.setText(user.getUserId());
                    reqName.setText(user.getName());
                    reqCourse.setText(courseInfo);
                    reqCourseTitle.setText(course.getCourseName());
                    requestedAt.setText(enrollRequest.getRequestedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                }else{
                    System.out.println(reqUserId==null);
                    System.out.println(reqName==null);
                    System.out.println(reqCourse==null);
                    System.out.println(reqCourseTitle==null);
                    System.out.println(requestedAt==null);
                }

                

                requestsContainer.getChildren().add(enrollReqPane);

                Button reqAcceptBtn = (Button) enrollReqPane.lookup("#reqAcceptBtn");
                Button reqDeclineBtn = (Button) enrollReqPane.lookup("#reqDeclineBtn");
                if (reqAcceptBtn != null) {
                    reqAcceptBtn.setOnAction(event -> {
                        acceptReq();
                        System.out.println("Accept button clicked for user: " + enrollRequest.getUser().getUserId());
                    });
                }
                if(reqDeclineBtn!=null){
                    reqDeclineBtn.setOnAction(event -> {
                        declineReq();
                    });
                }
                
            } catch (RuntimeException e) {
                e.printStackTrace();
                return;
            } catch (IOException e) {
                e.printStackTrace();
                return;
            } 


        }

        void acceptReq(){
                try {
                    ServerHandler.courseEnroll(SessionTracker.getSessionId(), enrollRequest.getRequestId());
                    requestsContainer.getChildren().remove(enrollReqPane);
                    requestCount--;
                    if(requestCount==0){
                        noRequestFoundLayer.setVisible(true);
                        noRequestFoundLayer.setManaged(true);
                    }else{
                        noRequestFoundLayer.setVisible(false);
                        noRequestFoundLayer.setManaged(false);
                    }

                } catch (UnauthorizedAccessException e) {
                    Router.routToLogin();
                    e.printStackTrace();
                } catch (RuntimeException e) {
                    e.printStackTrace();
                } catch (CouldNotConnectToServer e) {
                    e.printStackTrace();
                }

        }

        void declineReq(){
            try {
                ServerHandler.deleteEnrollRequest(SessionTracker.getSessionId(), enrollRequest.getRequestId());
                requestsContainer.getChildren().remove(enrollReqPane);
                requestCount--;
                if(requestCount==0){
                    noRequestFoundLayer.setVisible(true);
                    noRequestFoundLayer.setManaged(true);
                }


            } catch (UnauthorizedAccessException e) {
                e.printStackTrace();
                Router.routToLogin();
            } catch (RuntimeException e) {
                e.printStackTrace();
            } catch (CouldNotConnectToServer e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {

            List<EnrollRequest> enrollRequests = ServerHandler.getEnrollRequests(SessionTracker.getSessionId());
            for(EnrollRequest enrollRequest:enrollRequests){
                EnrollRequestInner enrollRequestInner = new EnrollRequestInner(enrollRequest);
                enrollRequestInner.addEnrollRequest();
            }
            requestCount = enrollRequests.size();
            if(enrollRequests.isEmpty()){
                noRequestFoundLayer.setVisible(true);
                noRequestFoundLayer.setManaged(true);
            }else{
                noRequestFoundLayer.setVisible(false);
                noRequestFoundLayer.setManaged(false);
            }

            
        } catch (UnauthorizedAccessException e) {
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            e.printStackTrace();
        } 
    }
    
}
