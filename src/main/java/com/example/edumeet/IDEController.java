package com.example.edumeet;

import javafx.embed.swing.SwingNode;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rsyntaxtextarea.Theme;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class IDEController {

    @FXML
    private SwingNode editorSwingNode;

    @FXML
    private TextArea outputConsole;

    @FXML
    private MenuItem newItem, openItem, saveItem;

    @FXML
    private Button runButton;

    private RSyntaxTextArea editor;
    private File currentFile = null;

    // Initialize the editor with syntax highlighting and code folding
    @FXML
    public void initialize() {

        editor = new RSyntaxTextArea();
        editor.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JAVA);
        editor.setCodeFoldingEnabled(true);
        editor.setWrapStyleWord(true);
        editor.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 18));
        editor.setBackground(Color.BLACK);

        try (InputStream in = RSyntaxTextArea.class
                .getResourceAsStream("/org/fife/ui/rsyntaxtextarea/themes/monokai.xml")) {
            Theme theme = Theme.load(in);    // parses the XML
            theme.apply(editor);           // paints everything
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        editor.setFont(editor.getFont().deriveFont(18f));
        // Embed the RSyntaxTextArea inside SwingNode
        SwingNode swingNode = editorSwingNode;
        createSwingContent(swingNode);


        // Set up action handlers for menu items
        newItem.setOnAction(e -> createNewFile());
        openItem.setOnAction(e -> openFile());
        saveItem.setOnAction(e -> saveFile());
        runButton.setOnAction(e -> runCode());
    }

    // Create Swing content (RSyntaxTextArea) and embed it in SwingNode
    private void createSwingContent(SwingNode swingNode) {
        JPanel panel = new JPanel();
        panel.add(editor);

        panel.setLayout(new BorderLayout());
        panel.add(editor, BorderLayout.CENTER);
        panel.setBackground(Color.BLACK);


        JScrollPane scrollPane = new JScrollPane(panel);

        swingNode.setContent(scrollPane);
    }


    // Handle the "New" menu item: create a new file
    private void createNewFile() {
        editor.setText("");
        currentFile = null;
        outputConsole.setText("");
    }

    // Handle the "Open" menu item: open an existing file
    private void openFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Java Files", "*.java"));
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                editor.setText("");
                String line;
                while ((line = reader.readLine()) != null) {
                    editor.append(line + "\n");
                }
                currentFile = file;
                outputConsole.setText("");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    // Handle the "Save" menu item: save the current file
    private void saveFile() {
        if (currentFile == null) {
            saveFileAs();
        } else {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile))) {
                writer.write(editor.getText());
                outputConsole.setText("File saved to " + currentFile.getAbsolutePath());
            } catch (IOException ex) {
                outputConsole.setText("Error saving file: " + ex.getMessage());
            }
        }
    }

    // Prompt the user to choose a location to save the file
    private void saveFileAs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Java Files", "*.java"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            currentFile = file;
            saveFile();
        }
    }

    // Handle the "Run" button: compile and run the code
    private void runCode() {
        try {

            outputConsole.setText("");
            if (currentFile == null) {
                saveFileAs();
                if (currentFile == null) {
                    return;
                }
            }


            saveFile();


            Process compileProcess = new ProcessBuilder("javac", currentFile.getAbsolutePath()).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(compileProcess.getErrorStream()));
            String line;
            StringBuilder errorOutput = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                errorOutput.append(line).append("\n");
            }

            int compileResult = compileProcess.waitFor();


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


    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
