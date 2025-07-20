package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import com.example.edumeet.models.*;

public class LessonCardController implements Initializable {
    @FXML
    private HBox dropBox;
    @FXML
    private Label lessonName;
    @FXML
    private Text lessonSummary;
    @FXML
    private VBox  attachmentsContainer;

    private Lesson lesson;
    @FXML
    private void dropDownClicked(MouseEvent event) {
        if(!dropBox.isVisible()) {
            if(lesson.getLessonContent() != null) {
                lessonSummary.setText(lesson.getLessonContent());
            } else {
                try{
                    if(!Router.requestValidate()){
                        return;
                    }
                    lesson = ServerHandler.getLesson(SessionTracker.getSessionId(), lesson.getLessonId());
                    lessonSummary.setText(lesson.getLessonContent());
                    loadAttachments(lesson);

                } catch (Exception e) {
                    lessonSummary.setText("No content available");
                    e.printStackTrace();
                }
            }
            dropBox.setVisible(true);
            
            dropBox.setManaged(true);
        } else {
            dropBox.setVisible(false);
            dropBox.setManaged(false);
        }
        // dropBox.setVisible(!dropBox.isVisible());
        // dropBox.setManaged(!dropBox.isManaged());
        System.out.println("clicked");
    }
    public void init(Lesson lesson){
        this.lesson = lesson;
        setter();
    }
    private void setter(){
        //set the lesson from course
        lessonName.setText(lesson.getLessonName());
    }

    void loadAttachments(Lesson lesson){
        attachmentsContainer.getChildren().clear();
        
        if(lesson.getFiles() == null || lesson.getFiles().isEmpty()){
            return;
        }
        for(FileContent file:lesson.getFiles()){
            AttachmentFile attachmentFile = new AttachmentFile(file);
            attachmentFile.addAttachment();
        }
    }

    class AttachmentFile{
        FileContent fileContent;
        public AttachmentFile(FileContent fileContent) {
            this.fileContent = fileContent;
        }
        @FXML
        void addAttachment() {
            // Logic to add an attachment
            HBox attachmentBox;
            try {
                attachmentBox = FXMLLoader.load(getClass().getResource("fileAttachmentComponent.fxml"));
                attachmentBox.getStyleClass().add("fileBox");
                
                Label fileNameLabel = (Label) attachmentBox.lookup("#fileNameLabel");
                if (fileNameLabel != null && fileContent != null && fileContent.getFileName() != null) {
                    fileNameLabel.setText(fileContent.getFileName());
                }
                attachmentBox.setOnMouseClicked(event -> {
                    // Logic to handle attachment click, e.g., open file or show details
                    try {
                        byte[] fileData = ServerHandler.getFile(SessionTracker.getSessionId(), fileContent.getFileId());
                        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
                        fileChooser.setTitle("Save Attachment");
                        fileChooser.setInitialFileName(fileContent.getFileName());
                        java.io.File selectedFile = fileChooser.showSaveDialog(attachmentBox.getScene().getWindow());
                        if (selectedFile != null) {
                            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(selectedFile)) {
                                fos.write(fileData);
                            } catch (IOException ex) {
                                ex.printStackTrace();
                            }
                        }
                    } catch (UnauthorizedAccessException e) {
                        // TODO Auto-generated catch block
                        Router.routToLogin();
                    } catch (RuntimeException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    } catch (CouldNotConnectToServer e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    } 
                    System.out.println("Attachment clicked: " + fileContent.getFileName());
                });
                
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return;
            }
            attachmentsContainer.getChildren().add(attachmentBox);
        }

    }



    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dropBox.setVisible(false);
        dropBox.setManaged(false);
    }
}
