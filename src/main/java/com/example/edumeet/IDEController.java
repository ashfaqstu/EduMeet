package com.example.edumeet;

import javafx.embed.swing.SwingNode;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.DirectoryChooser;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rsyntaxtextarea.Theme;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

public class IDEController {

    @FXML
    private TabPane tabPane;

    @FXML
    private TextArea outputConsole;

    @FXML
    private MenuItem newItem, openItem, saveItem, openFolderItem;

    @FXML
    private Button runButton, minimizeButton;

    @FXML
    private TreeView<String> fileTreeView;

    private Map<Tab, RSyntaxTextArea> editorTabs = new HashMap<>();
    private Map<Tab, File> tabFiles = new HashMap<>();
    private boolean isOutputConsoleVisible = true;

    private String currentFileName = null; // Store the file name and extension when new file is created
    private File currentFolder = null; // Store the folder selected by the user

    // Initialize the editor with syntax highlighting and code folding
    @FXML
    public void initialize() {

        // Set up action handlers for menu items
        newItem.setOnAction(e -> createNewFile());
        openItem.setOnAction(e -> openFile());
        saveItem.setOnAction(e -> saveFile());
        runButton.setOnAction(e -> runCode());
        minimizeButton.setOnAction(e -> toggleOutputConsole());
        openFolderItem.setOnAction(e -> openFolder());

        // Initially, start without any tabs.
        fileTreeView.setCellFactory(param -> new TreeCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setGraphic(new ImageView(new Image("file:icons/file-icon.png")));  // You can use an icon for files
                }
            }
        });

        // When a file is clicked in the TreeView, open it in a new tab
        fileTreeView.setOnMouseClicked(event -> openFileFromTreeView(event));
    }
    private void createNewFile() {
        // Prompt the user to enter the file name with extension (e.g., file.java)
        TextInputDialog fileNameDialog = new TextInputDialog();
        fileNameDialog.setTitle("Create New File");
        fileNameDialog.setHeaderText("Enter file name with extension (e.g., file.java)");
        fileNameDialog.setContentText("File Name:");

        fileNameDialog.showAndWait().ifPresent(fileName -> {
            if (fileName.isEmpty()) {
                showError("File name cannot be empty.");
                return;
            }

            // Store the file name for later use when running the code
            currentFileName = fileName;

            // Create a new tab and editor for the new file
            Tab newTab = new Tab(fileName);
            RSyntaxTextArea editor = createEditor();
            editorTabs.put(newTab, editor);

            // Add the editor to the tab content
            SwingNode swingNode = new SwingNode();
            createSwingContent(swingNode, editor);
            newTab.setContent(swingNode);
            tabPane.getTabs().add(newTab);
            tabFiles.put(newTab, null); // No file initially for the new tab

            // Make the new tab the active tab
            tabPane.getSelectionModel().select(newTab);
        });
    }
    private void openFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("All Files", "*.*"));
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            // Create a new tab for the opened file
            Tab newTab = new Tab(file.getName());
            RSyntaxTextArea editor = createEditor();
            editorTabs.put(newTab, editor);

            // Add the editor to the tab content
            SwingNode swingNode = new SwingNode();
            createSwingContent(swingNode, editor);
            newTab.setContent(swingNode);
            tabPane.getTabs().add(newTab);
            tabFiles.put(newTab, file);

            // Load the file content into the editor
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                editor.setText("");
                String line;
                while ((line = reader.readLine()) != null) {
                    editor.append(line + "\n");
                }
            } catch (IOException ex) {
                showError("Error reading file: " + ex.getMessage());
            }

            // Make the new tab the active tab
            tabPane.getSelectionModel().select(newTab);
        }
    }

    // Allow the user to open a folder
    private void openFolder() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        File folder = directoryChooser.showDialog(null);

        if (folder != null) {
            currentFolder = folder;
            populateTreeView(folder);
        }
    }

    // Populate the TreeView with files and folders inside the selected folder
    private void populateTreeView(File folder) {
        TreeItem<String> rootItem = new TreeItem<>(folder.getName(), new ImageView(new Image("file:icons/folder-icon.png")));
        rootItem.setExpanded(true);

        // Traverse the folder and add its contents to the TreeView
        try {
            Files.walk(folder.toPath(), 1).forEach(path -> {
                if (Files.isDirectory(path)) {
                    TreeItem<String> folderItem = new TreeItem<>(path.getFileName().toString(), new ImageView(new Image("file:icons/folder-icon.png")));
                    rootItem.getChildren().add(folderItem);
                } else {
                    TreeItem<String> fileItem = new TreeItem<>(path.getFileName().toString(), new ImageView(new Image("file:icons/file-icon.png")));
                    rootItem.getChildren().add(fileItem);
                }
            });
        } catch (IOException e) {
            showError("Error reading the directory: " + e.getMessage());
        }

        fileTreeView.setRoot(rootItem);
    }

    // Open a file from the TreeView
    private void openFileFromTreeView(MouseEvent event) {
        TreeItem<String> selectedItem = fileTreeView.getSelectionModel().getSelectedItem();

        if (selectedItem != null && selectedItem.getParent() != null) {
            File file = new File(currentFolder, selectedItem.getValue());

            if (file.exists() && file.isFile()) {
                openFileInTab(file);
            }
        }
    }

    // Open a file in a new tab
    private void openFileInTab(File file) {
        try {
            Tab newTab = new Tab(file.getName());
            RSyntaxTextArea editor = createEditor();
            editorTabs.put(newTab, editor);

            // Add the editor to the tab content
            SwingNode swingNode = new SwingNode();
            createSwingContent(swingNode, editor);
            newTab.setContent(swingNode);
            tabPane.getTabs().add(newTab);
            tabFiles.put(newTab, file);

            // Load the file content into the editor
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                editor.setText("");
                String line;
                while ((line = reader.readLine()) != null) {
                    editor.append(line + "\n");
                }
            } catch (IOException ex) {
                showError("Error reading file: " + ex.getMessage());
            }

            // Make the new tab the active tab
            tabPane.getSelectionModel().select(newTab);
        } catch (Exception ex) {
            showError("Error opening file: " + ex.getMessage());
        }
    }

    private RSyntaxTextArea createEditor() {
        RSyntaxTextArea editor = new RSyntaxTextArea();
        editor.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_JAVA);
        editor.setCodeFoldingEnabled(true);
        editor.setWrapStyleWord(true);
        editor.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 18));
        editor.setBackground(Color.BLACK);
        try (InputStream in = RSyntaxTextArea.class
                .getResourceAsStream("/org/fife/ui/rsyntaxtextarea/themes/monokai.xml")) {
            Theme theme = Theme.load(in);    // parses the XML
            theme.apply(editor);           // applies the theme
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return editor;
    }

    private void createSwingContent(SwingNode swingNode, RSyntaxTextArea editor) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.add(editor, BorderLayout.CENTER);
        panel.setBackground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(panel);
        swingNode.setContent(scrollPane);
    }

    // Save file functionality
    private void saveFile() {
        Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
        File file = tabFiles.get(selectedTab);

        if (file == null) {
            saveFileAs();
        } else {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(editorTabs.get(selectedTab).getText());
                outputConsole.setText("File saved to " + file.getAbsolutePath());
            } catch (IOException ex) {
                outputConsole.setText("Error saving file: " + ex.getMessage());
            }
        }
    }

    private void saveFileAs() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Java Files", "*.java"));
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
            tabFiles.put(selectedTab, file);
            saveFile();
        }
    }

    private void runCode() {
        Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
        File file = tabFiles.get(selectedTab);

        try {
            outputConsole.setText("");

            if (file == null) {
                file = createTemporaryFile(currentFileName);
                if (file == null) {
                    return;
                }
            }

            // Detect file extension and run respective commands
            String fileName = file.getName().toLowerCase();
            String extension = fileName.substring(fileName.lastIndexOf(".") + 1);

            Process compileProcess = null;
            Process runProcess = null;

            if (extension.equals("java")) {
                // Extract the name of the public class
                String className = extractJavaClassName(file);
                if (className == null) {
                    outputConsole.setText("Error: No public class found in the Java file.");
                    return;
                }

                // Compile the Java file using the class name
                compileProcess = new ProcessBuilder("javac", file.getAbsolutePath()).start();
                int compileResult = compileProcess.waitFor();
                if (compileResult != 0) {
                    handleProcessErrors(compileProcess);
                    return;
                }

                // Run the Java file
                runProcess = new ProcessBuilder("java", "-cp", file.getParent(), className).start();
            } else if (extension.equals("cpp")) {
                compileProcess = new ProcessBuilder("g++", file.getAbsolutePath(), "-o", file.getAbsolutePath().replace(".cpp", "")).start();
                int compileResult = compileProcess.waitFor();
                if (compileResult != 0) {
                    handleProcessErrors(compileProcess);
                    return;
                }

                runProcess = new ProcessBuilder(file.getAbsolutePath().replace(".cpp", "")).start();
            } else if (extension.equals("c")) {
                compileProcess = new ProcessBuilder("gcc", file.getAbsolutePath(), "-o", file.getAbsolutePath().replace(".c", "")).start();
                int compileResult = compileProcess.waitFor();
                if (compileResult != 0) {
                    handleProcessErrors(compileProcess);
                    return;
                }

                runProcess = new ProcessBuilder(file.getAbsolutePath().replace(".c", "")).start();
            } else if (extension.equals("py")) {
                runProcess = new ProcessBuilder("python", file.getAbsolutePath()).start();
            } else {
                outputConsole.setText("Unsupported file type.");
                return;
            }

            // Capture and display the output or errors
            BufferedReader reader = new BufferedReader(new InputStreamReader(runProcess.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(runProcess.getErrorStream()));
            StringBuilder output = new StringBuilder();
            StringBuilder errorOutput = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            while ((line = errorReader.readLine()) != null) {
                errorOutput.append(line).append("\n");
            }

            if (errorOutput.length() > 0) {
                outputConsole.setText("Error during execution:\n" + errorOutput.toString());
            } else {
                outputConsole.setText(output.toString());
            }

        } catch (IOException | InterruptedException e) {
            showError("An error occurred: " + e.getMessage());
        }
    }

    // Extract the public class name from a Java file
    private String extractJavaClassName(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("public class ")) {
                    // Extract the class name after "public class"
                    return line.split(" ")[2].trim();
                }
            }
        } catch (IOException e) {
            showError("Error reading Java file: " + e.getMessage());
        }
        return null;
    }




    private void handleProcessErrors(Process process) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
        StringBuilder errorOutput = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            errorOutput.append(line).append("\n");
        }
        outputConsole.setText("Compilation Error:\n" + errorOutput.toString());
    }


    // Create a temporary file
    private File createTemporaryFile(String fileName) {
        // Create a temporary file with the name provided by the user
        File tempFile = new File(System.getProperty("java.io.tmpdir"), fileName);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
            writer.write(editorTabs.get(tabPane.getSelectionModel().getSelectedItem()).getText());
        } catch (IOException e) {
            showError("Error creating temporary file: " + e.getMessage());
        }
        return tempFile;
    }
    @FXML private VBox outputVBox;
    // Toggle output console visibility
    private void toggleOutputConsole() {
        if (isOutputConsoleVisible) {
            outputConsole.setVisible(false);
            outputConsole.setManaged(false);
            outputVBox.setVisible(false);
            outputVBox.setManaged(false);
            minimizeButton.setText("Restore Output");
        } else {
            outputConsole.setVisible(true);
            outputConsole.setManaged(true);
            outputVBox.setVisible(true);
            outputVBox.setManaged(true);
            minimizeButton.setText("Minimize Output");

        }
        isOutputConsoleVisible = !isOutputConsoleVisible;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
