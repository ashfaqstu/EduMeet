package com.example.edumeet;

import javafx.scene.control.Button;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import com.example.edumeet.models.Blog;
import com.example.edumeet.models.Comment;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class BlogDetailsPageController implements Initializable {
    @FXML
    private Label blogTitle;
    @FXML
    private Label blogCreatedBy;
    @FXML
    private Label blogCreatedAt;
    @FXML
    private Text blogContent;
    @FXML
    private VBox blogCommentsContainer;
    @FXML
    private Button blogCommentButton;

    private String blogId;
    private Blog blog;
    private CommonController commonController;
    private ForumPanelController parentController;

    private Map<String, Comment> commentMap = new HashMap<>();
    private Map<Comment, List<Comment>> commentAdjacencyList = new HashMap<>();
    
    private StackPane stackPane;
    private VBox vBox;
    @FXML
    void backClicked(){
        stackPane.getChildren().remove(this.stackPane.getChildren().size() - 1);
        vBox.setEffect(null);
        parentController.setIsStackOpen(false);
//        FXMLLoader loader = new FXMLLoader();
//        loader.setLocation(getClass().getResource("forumPanel.fxml"));
//        try {
//            StackPane page=loader.load();
//            ForumPanelController forumPanelController = loader.getController();
//            forumPanelController.setCommonController(commonController); // Set the common controller reference
//            commonController.getLayout().setCenter(page);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
    }
    void setVariables( StackPane stackPane,VBox vbox) {
        this.stackPane = stackPane;
        this.vBox = vbox;
    }

    

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialization logic here, if needed
        
    }


    class CommentInner {
        // This class can be used to represent a comment on the blog
        // You can add properties and methods as needed
        Comment comment;
        VBox commentPane;
        VBox parentCommentsContainer;
        VBox thisCommentsContainer;
        private boolean isReplyActive = false;

        

        CommentInner(Comment comment, VBox parentCommentsContainer) {
            this.comment = comment;
            this.parentCommentsContainer = parentCommentsContainer;
        }
        VBox getThisCommentsContainer() {
            return thisCommentsContainer;
        }

        void loadComment() {
            try {
                commentPane = FXMLLoader.load(getClass().getResource("blogCommentComponent.fxml"));
                Label blogCommentorName = (Label) commentPane.lookup("#blogCommentorName");
                Text blogCommentText = (Text) commentPane.lookup("#blogCommentText");
                Label blogCommentCreatedAt = (Label) commentPane.lookup("#blogCommentCreatedAt");

                if (blogCommentorName != null && blogCommentText != null && blogCommentCreatedAt != null) {
                    blogCommentorName.setText(comment.getCreatedBy());
                    blogCommentText.setText(comment.getCommentText());
                    blogCommentCreatedAt.setText(comment.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                }
                parentCommentsContainer.getChildren().add(commentPane);
                thisCommentsContainer = (VBox) commentPane.lookup("#blogRepliesContainer");
                Button replyButton = (Button) commentPane.lookup("#blogCommentReplyButton");
                if (replyButton != null) {
                    replyButton.setOnAction(event -> {
                        // Logic to handle reply button click
                        // You can open a dialog or a new pane to add a reply
                        if(isReplyActive) {
                            // If reply is already active, do nothing or show a message
                            return;
                        }
                        isReplyActive = true;
                        try {
                            Pane commentingPane = FXMLLoader.load(getClass().getResource("blogCommentingComponent.fxml"));

                            TextArea commentingText = (TextArea) commentingPane.lookup("#blogCommentingText");
                            Button commentSendButton = (Button) commentingPane.lookup("#blogCommentSendButton");
                            Button commentCancelButton = (Button) commentingPane.lookup("#blogCommentCancelButton");
                            commentSendButton.setOnAction(sendEvent -> {
                                String replyText = commentingText.getText();
                                if (replyText.isEmpty()) {
                                    // Show an error message
                                    return;
                                }
                                try {
                                    Comment newComment = ServerHandler.commentInBlog(SessionTracker.getSessionId(), blogId, commentingText.getText(), comment.getCommentId());
                                    commentAdjacencyList.put(newComment, new ArrayList<>());
                                    commentMap.put(newComment.getCommentId(), newComment);
                                    commentAdjacencyList.get(comment).add(newComment);
                                    loadCommentTree(newComment, thisCommentsContainer);
                                    thisCommentsContainer.getChildren().remove(commentingPane);
                                    isReplyActive = false;
//                                    FXMLLoader loader = new FXMLLoader(getClass().getResource("blogDetailsPage.fxml"));
//                                    Pane blogDetailsPane;
//                                    try {
//                                        blogDetailsPane = loader.load();
//                                    } catch (IOException e) {
//                                        e.printStackTrace();
//                                        return;
//                                    }
//                                    BlogDetailsPageController blogDetailsController = loader.getController();
//                                    blogDetailsController.init(blog, parentController);
//                                    blogDetailsController.setCommonController(commonController);
//                                    commonController.getLayout().setCenter(blogDetailsPane);

                                } catch (UnauthorizedAccessException e) {
                                    Router.routToLogin();
                                    e.printStackTrace();
                                } catch (RuntimeException e) {
                                    e.printStackTrace();
                                } catch (CouldNotConnectToServer e) {
                                    e.printStackTrace();
                                }
                                
                            });
                            commentCancelButton.setOnAction(cancelEvent -> {
                                // Logic to handle cancel button click
                                // You can close the dialog or clear the text field
                                thisCommentsContainer.getChildren().remove(commentingPane);
                                isReplyActive = false;
                            });
                            thisCommentsContainer.getChildren().addFirst(commentingPane);

                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        
                        System.out.println("Reply button clicked for comment: " + comment.getCommentText());
                    });
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }   

    }

    private boolean isCommentActive = false;
    private void commentButtonListener(){
        if (isCommentActive) {
            // If comment section is already active, do nothing or show a message
            return;
        }
        isCommentActive = true;
        try {
            Pane commentingPane = FXMLLoader.load(getClass().getResource("blogCommentingComponent.fxml"));
            TextArea commentingText = (TextArea) commentingPane.lookup("#blogCommentingText");
            Button commentSendButton = (Button) commentingPane.lookup("#blogCommentSendButton");
            Button commentCancelButton = (Button) commentingPane.lookup("#blogCommentCancelButton");
            
            commentSendButton.setOnAction(sendEvent -> {
                String commentText = commentingText.getText();
                if (commentText.isEmpty()) {
                    // Show an error message
                    return;
                }
                try {
                    Comment newComment = ServerHandler.commentInBlog(SessionTracker.getSessionId(), blogId, commentingText.getText(), "");
                    commentAdjacencyList.put(newComment, new ArrayList<>());
                    commentMap.put(newComment.getCommentId(), newComment);
                    loadCommentTree(newComment, blogCommentsContainer);
                    blogCommentsContainer.getChildren().remove(commentingPane);
                    isCommentActive = false;

//                    FXMLLoader loader = new FXMLLoader(getClass().getResource("blogDetailsPage.fxml"));
//                    Pane blogDetailsPane;
//                    try {
//                        blogDetailsPane = loader.load();
//                    } catch (IOException e) {
//                        e.printStackTrace();
//                        return;
//                    }
//                    BlogDetailsPageController blogDetailsController = loader.getController();
//                    blogDetailsController.init(blog, parentController);
//                    blogDetailsController.setCommonController(commonController);
//                    commonController.getLayout().setCenter(blogDetailsPane);

                } catch (UnauthorizedAccessException e) {
                    Router.routToLogin();
                    e.printStackTrace();
                } catch (RuntimeException e) {
                    e.printStackTrace();
                } catch (CouldNotConnectToServer e) {
                    e.printStackTrace();
                }
            });
            
            commentCancelButton.setOnAction(cancelEvent -> {
                // Logic to handle cancel button click
                // You can close the dialog or clear the text field
                blogCommentsContainer.getChildren().remove(commentingPane);
                isCommentActive = false;
            });
            
            blogCommentsContainer.getChildren().addFirst(commentingPane);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void init(Blog blog, ForumPanelController parentController) {
        this.blogId = blog.getBlogId();
        this.parentController = parentController;
        

        try {
            this.blog = ServerHandler.getBlog(SessionTracker.getSessionId(), blogId);
        } catch (UnauthorizedAccessException e) {
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            e.printStackTrace();
        }

        setBlogDetails(this.blog);

        
        blogCommentButton.setOnAction(event -> {
            commentButtonListener();
        });

    }


    
    public void setCommonController(CommonController commonController) {
        this.commonController = commonController;
    }
    

    public void setBlogDetails(Blog blog) {
        this.blogTitle.setText(blog.getBlogTitle());
        this.blogCreatedBy.setText(blog.getCreatedBy());
        this.blogCreatedAt.setText(blog.getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        this.blogContent.setText(blog.getBlogContent());

        this.blogCommentsContainer.getChildren().clear();
        for (Comment comment : blog.getComments()) {
            commentAdjacencyList.put(comment, new ArrayList<>());
            commentMap.put(comment.getCommentId(), comment);
        }

        for(Comment comment : blog.getComments()) {
            if(!comment.getParentCommentId().isEmpty()){
                commentAdjacencyList.get(commentMap.get(comment.getParentCommentId())).add(comment);
            }
        }

        for (Comment comment : blog.getComments()) {
            if(comment.getParentCommentId().isEmpty()) {
                loadCommentTree(comment, blogCommentsContainer);
            }
        }
    }

    //comment tree loader

    public void loadCommentTree(Comment comment, VBox parentCommentsContainer) {
        CommentInner commentInner = new CommentInner(comment, parentCommentsContainer);
        commentInner.loadComment();
        VBox thisCommentsContainer = commentInner.getThisCommentsContainer();
        
        for (Comment reply : commentAdjacencyList.get(comment)) {
            loadCommentTree(reply, thisCommentsContainer);
        }
    }

    public void setBlogId(String blogId) {
        this.blogId = blogId;
    }

    public String getBlogId() {
        return blogId;
    }
    
}
