package com.example.edumeet;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.fife.ui.rsyntaxtextarea.*;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;

import javafx.embed.swing.SwingNode;

import javax.swing.*;
import java.io.*;

public class IDEApp extends Application {

    private RSyntaxTextArea editor = new RSyntaxTextArea();
    private TextArea outputConsole = new TextArea();
    private File currentFile = null;
    @Override
    public void start(Stage primaryStage) {
        // Set up the editor for syntax highlighting
        editor.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JAVA);
        editor.setCodeFoldingEnabled(true);  // Enable code folding
        editor.setWrapStyleWord(true);  // Wrap long lines
        editor.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 14));  // Set font for RSyntaxTextArea

        // Create a SwingNode to embed RSyntaxTextArea in JavaFX
        SwingNode swingNode = new SwingNode();
        createSwingContent(swingNode);  // Initialize the SwingNode with the RSyntaxTextArea content

        // Set up the output console for displaying results
        outputConsole.setEditable(false);
        outputConsole.setStyle("-fx-font-family: Consolas; -fx-font-size: 14;");

        // Create a Menu Bar with File operations
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        MenuItem newItem = new MenuItem("New");
        MenuItem openItem = new MenuItem("Open");
        MenuItem saveItem = new MenuItem("Save");
        fileMenu.getItems().addAll(newItem, openItem, saveItem);
        menuBar.getMenus().add(fileMenu);

        // File operation event handlers
        newItem.setOnAction(e -> createNewFile());  // Prompt for new file
        openItem.setOnAction(e -> openFile(primaryStage));  // Open existing file
        saveItem.setOnAction(e -> {
            if (currentFile == null) {
                saveFileAs(primaryStage);  // Prompt to save if no file exists
            } else {
                saveFile(currentFile);  // Auto-save if file already exists
            }
        });

        // Run button to compile and run the code
        Button runButton = new Button("Run");
        runButton.setOnAction(e -> runCode());

        // Layout setup
        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(swingNode);  // Set the SwingNode as the center component in the layout
        root.setBottom(outputConsole);  // Set output console at the bottom
        root.setRight(runButton);  // Set the Run button on the right

        // Set up the Scene and Stage
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Java IDE");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Method to create Swing content and set it into SwingNode
    private void createSwingContent(SwingNode swingNode) {
        JPanel panel = new JPanel();
        panel.add(editor);
        swingNode.setContent(panel);  // Embed the Swing component (RSyntaxTextArea) into the SwingNode
    }

    // Method to create a new file
    private void createNewFile() {
        editor.setText("");  // Clear the editor
        currentFile = null;  // Set current file to null (no file saved)
        saveFileAs(null);  // Prompt for save
    }

    // Method to open an existing file
    private void openFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Java Files", "*.java"));
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                editor.setText("");  // Clear editor
                String line;
                while ((line = reader.readLine()) != null) {
                    editor.append(line + "\n");
                }
                currentFile = file;  // Set the current file
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    // Method to save the file (when we have a file path)
    private void saveFile(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(editor.getText());
            outputConsole.setText("File saved to " + file.getAbsolutePath());
        } catch (IOException ex) {
            outputConsole.setText("Error saving file: " + ex.getMessage());
        }
    }

    // Method to prompt for saving a file with a custom name
    private void saveFileAs(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Java Files", "*.java"));
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            currentFile = file;  // Set the file to be saved
            saveFile(file);  // Save the file
        }
    }

    // Method to compile and run the code entered in the editor
    private void runCode() {
        try {
            // Clear the output console before running the code
            outputConsole.setText("");

            // If no file is selected, prompt for saving
            if (currentFile == null) {
                saveFileAs(null);  // Prompt for save
                if (currentFile == null) {
                    return;  // If still no file, stop execution
                }
            }

            // Save the code to the selected file (auto-save)
            saveFile(currentFile);

            // Compile the code using javac
            Process compileProcess = new ProcessBuilder("javac", currentFile.getAbsolutePath()).start();

            // Capture the error output if compilation fails
            BufferedReader reader = new BufferedReader(new InputStreamReader(compileProcess.getErrorStream()));
            String line;
            StringBuilder errorOutput = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                errorOutput.append(line).append("\n");
            }

            int compileResult = compileProcess.waitFor();

            // Check if the compilation was successful
            if (compileResult != 0) {
                outputConsole.setText("Compilation Error:\n" + errorOutput.toString());
                return;
            }

            // Get the class name (no .java extension)
            String className = currentFile.getName().replace(".java", "");

            // Ensure the current directory is the classpath when running the program
            Process runProcess = new ProcessBuilder("java", "-cp", currentFile.getParent(), className).start();

            // Read and capture the output of the executed program (from both standard output and error)
            BufferedReader runReader = new BufferedReader(new InputStreamReader(runProcess.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(runProcess.getErrorStream()));
            StringBuilder output = new StringBuilder();
            StringBuilder errorOutputRun = new StringBuilder();

            // Reading standard output
            while ((line = runReader.readLine()) != null) {
                output.append(line).append("\n");
            }

            // Reading error output if there's any
            while ((line = errorReader.readLine()) != null) {
                errorOutputRun.append(line).append("\n");
            }

            // Display the output of the program or errors
            if (errorOutputRun.length() > 0) {
                outputConsole.setText("Error during execution:\n" + errorOutputRun.toString());
            } else {
                outputConsole.setText(output.toString());
            }

        } catch (IOException | InterruptedException e) {
            showError("An error occurred: " + e.getMessage());
        }
    }




    // Method to display error messages in the output console
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Launch the IDE application
    public static void main(String[] args) {
        launch(args);
    }
}
