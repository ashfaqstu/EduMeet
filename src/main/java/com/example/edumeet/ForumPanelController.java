package com.example.edumeet;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;


import com.example.edumeet.models.Blog;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ForumPanelController implements Initializable {
    @FXML
    private VBox blogsContainer;
    @FXML
    private Pane noBlogFoundLayer;

    private CommonController commonController;
    @FXML
    private StackPane panelStackPane;
    @FXML
    private VBox mainVbox;
    private boolean isStackOpen = false;
    @FXML
    private void createBlogButtonClicked() {
        if(isStackOpen) {
            // If blog details page is already active, do not open create blog page
            return;
        }
        mainVbox.setEffect(new GaussianBlur(10));

        panelStackPane.getChildren().add(getBlogCreatePage());
        setIsStackOpen(true);

    }

    public void setIsStackOpen(boolean isStackOpen) {
        this.isStackOpen = isStackOpen;
    }



    //helper loader
    public Pane getBlogCreatePage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("blogCreatePage.fxml"));
            Pane createBlogPane = loader.load();
            BlogCreatePageController blogCreatePageController = loader.getController();
            blogCreatePageController.setCommonController(commonController);
            blogCreatePageController.setVariables(panelStackPane,mainVbox, this);
            return createBlogPane;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

        
    

    

    class BlogInner {
        // This class can be used to represent a blog post
        // You can add properties and methods as needed
        Blog blog;
        Pane blogPane;
        BlogInner(Blog blog) {
            this.blog = blog;
        }
        void addBlog() {
            try {
                blogPane = FXMLLoader.load(getClass().getResource("blogOverViewComponent.fxml"));
                Label blogTitle = (Label) blogPane.lookup("#blogTitle");
                Label blogCreatedBy = (Label) blogPane.lookup("#blogCreatedBy");
                Label blogCreatedAt = (Label) blogPane.lookup("#blogCreatedAt");

                if (blogTitle != null && blogCreatedBy != null && blogCreatedAt != null) {
                    System.out.println("Blog Title: " + blog.getBlogTitle());
                    blogTitle.setText(blog.getBlogTitle());
                    blogCreatedBy.setText(blog.getCreatedBy());
                    blogCreatedAt.setText(blog.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                }
                blogsContainer.getChildren().add(blogPane);
                blogPane.setOnMouseClicked(event -> {
                    if(isStackOpen) {
                        // If blog details page is already active, do not open blog details page
                        return;
                    }
                    try {

                        FXMLLoader loader = new FXMLLoader(getClass().getResource("blogDetailsPage.fxml"));
                        VBox blogDetailsPane = loader.load();
                        blogDetailsPane.setAlignment(Pos.CENTER );
                        BlogDetailsPageController blogDetailsController = loader.getController();
                        blogDetailsController.init(blog, ForumPanelController.this);
                        blogDetailsController.setCommonController(commonController);
//                        commonController.getLayout().setCenter(blogDetailsPane);
                        mainVbox.setEffect(new GaussianBlur(10));
                        blogDetailsController.setVariables(panelStackPane,mainVbox);
                        panelStackPane.getChildren().add(blogDetailsPane);
                        setIsStackOpen(true);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        List<Blog> blogs;
        try {
            blogs = ServerHandler.getBlogList(SessionTracker.getSessionId());
        } catch (UnauthorizedAccessException e) {
            Router.routToLogin();
            e.printStackTrace();
            return;
        } catch (RuntimeException e) {
            e.printStackTrace();
            return;
        } catch (CouldNotConnectToServer e) {
            e.printStackTrace();
            return;
        }
        if (blogs.isEmpty()) {
            noBlogFoundLayer.setVisible(true);
            noBlogFoundLayer.setManaged(true);
        } else {
            noBlogFoundLayer.setVisible(false);
            noBlogFoundLayer.setManaged(false);
            
            for (Blog blog : blogs) {
                BlogInner blogInner = new BlogInner(blog);
                blogInner.addBlog();
            }
        }
    }

    public void setCommonController(CommonController commonController) {
        this.commonController = commonController;
    }

}
