package com.example.edumeet;

import java.net.URL;
import java.util.ResourceBundle;

import com.example.edumeet.models.Blog;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class BlogCreatePageController implements Initializable{
    @FXML
    TextField blogTitleField;
    @FXML
    TextArea blogTextArea;
    @FXML
    Button createButton;

    
    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }
    private CommonController commonController;
    public void setCommonController(CommonController commonController) {
        this.commonController = commonController;
    }
    @FXML
    void backClicked() {
        commonController.getLayout().setCenter(commonController.getForumPanel());
    }
    @FXML
    void createButtonClicked() {
        String title = blogTitleField.getText();
        String content = blogTextArea.getText();

        if (title.isEmpty() || content.isEmpty()) {
            // Show an error message
            return;
        }

        Blog newBlog = new Blog();
        newBlog.setBlogTitle(title);
        newBlog.setBlogContent(content);

        try {
            ServerHandler.createBlog(SessionTracker.getSessionId(), title, content);
        } catch (UnauthorizedAccessException e) {
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            e.printStackTrace();
        }

        commonController.getLayout().setCenter(commonController.getForumPanel());
    }
}
