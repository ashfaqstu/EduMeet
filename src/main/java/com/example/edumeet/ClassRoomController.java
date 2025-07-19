package your.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ListView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ClassRoomController {

    @FXML
    private VBox ongoingClassesContainer;

    @FXML
    private Button createClassButton;

    @FXML
    private TextField messageInput;

    @FXML
    private Button sendMessageButton;

    @FXML
    private ListView<String> chatListView;

    private ObservableList<String> chatMessages = FXCollections.observableArrayList();

    private String currentRole = "teacher"; // Can be set dynamically to "student" or "teacher"

    public void initialize() {
        // Set up chat messages list view
        chatListView.setItems(chatMessages);

        // Show teacher-specific controls if the role is teacher
        if ("teacher".equals(currentRole)) {
            createClassButton.setVisible(true);
        } else {
            createClassButton.setVisible(false);
        }

        // Set action for buttons
        createClassButton.setOnAction(event -> createClass());
        sendMessageButton.setOnAction(event -> sendMessage());
    }

    private void createClass() {
        // Logic to create a class and add it to the ongoing class list
        HBox classBox = new HBox(20);
        classBox.setStyle("-fx-background-color: #352a31; -fx-border-radius: 20; -fx-padding: 10;");

        // For now, adding a dummy class with teacher and student names
        Button classButton = new Button("CSE-101");
        classButton.setStyle("-fx-background-color: #6b1b99; -fx-text-fill: #f3e8ff; -fx-border-radius: 20; -fx-padding: 10;");

        // Add class to ongoing list
        ongoingClassesContainer.getChildren().add(classButton);
    }

    private void sendMessage() {
        String message = messageInput.getText();
        if (!message.isEmpty()) {
            chatMessages.add("Student: " + message); // Modify based on role (Teacher/Student)
            messageInput.clear();
            chatListView.scrollTo(chatMessages.size() - 1); // Scroll to the latest message
        }
    }
}
