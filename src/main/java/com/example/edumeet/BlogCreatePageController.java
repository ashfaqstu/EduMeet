package com.example.edumeet;

import java.net.URL;
import java.util.ResourceBundle;

import com.example.edumeet.models.Blog;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class BlogCreatePageController implements Initializable{
    @FXML
    TextField blogTitleField;
    @FXML
    TextArea blogTextArea;
    @FXML
    Button createButton;
    private VBox vBox;
    private StackPane stackPane;
    private ForumPanelController parentController;
    public void setVariables(StackPane stackPane, VBox vBox, ForumPanelController parentController) {
        this.stackPane = stackPane;
        this.vBox = vBox;
        this.parentController = parentController;
    }
    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }
    private CommonController commonController;
    public void setCommonController(CommonController commonController) {
        this.commonController = commonController;
    }
    @FXML
    void backClicked() {
        stackPane.getChildren().remove(this.stackPane.getChildren().size() - 1);
        vBox.setEffect(null);
        parentController.setIsStackOpen(false);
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
