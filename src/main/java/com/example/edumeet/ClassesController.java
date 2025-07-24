package com.example.edumeet;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.example.edumeet.models.LiveClass;
import com.example.edumeet.models.ScheduledClass;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class ClassesController implements Initializable{
    @FXML
    FlowPane scheduledClassesContainer;
    @FXML
    FlowPane liveClassesContainer;


    private CommonController commonController;
    public void setCommonController(CommonController commonController) {
        this.commonController = commonController;
    }


    

    void loadScheduledClasses() {
        // Logic to load scheduled classes
        if(!Router.requestValidate()) {
            // Handle invalid request
            return;
        }
        List<ScheduledClass> scheduledClasses;
        try {
            scheduledClasses = ServerHandler.getScheduledClassesStudent(SessionTracker.getSessionId());
            scheduledClassesContainer.getChildren().clear();
            for (ScheduledClass scheduledClass : scheduledClasses) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("classesScheduledClass.fxml"));
                VBox classBox = loader.load();
                ClassesScheduledClassController controller = loader.getController();
                controller.init(scheduledClass);
                controller.setParentController(this);
                controller.setCommonController(commonController);
                scheduledClassesContainer.getChildren().add(classBox);
            }
        } catch (UnauthorizedAccessException e) {
            // TODO Auto-generated catch block
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
    }

    void loadLiveClasses() {
        // Logic to load live classes
        if(!Router.requestValidate()) {
            // Handle invalid request
            return;
        }
        try {
			List<LiveClass> liveClasses = ServerHandler.getLiveClasses(SessionTracker.getSessionId());
            for(LiveClass liveClass : liveClasses) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("classesLiveClass.fxml"));
                VBox classBox = loader.load();
                ClassesLiveClassController controller = loader.getController();
                controller.init(liveClass);
                controller.setParentController(this);
                controller.setCommonController(commonController);
                liveClassesContainer.getChildren().add(classBox);
            }
		} catch (UnauthorizedAccessException e) {
            Router.routToLogin();
			e.printStackTrace();
		} catch (RuntimeException e) {
			e.printStackTrace();
		} catch (CouldNotConnectToServer e) {
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        
    }

    void init(CommonController commonController) {
        this.commonController = commonController;
        loadScheduledClasses();
        loadLiveClasses();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialization logic if needed
        
    }
}
