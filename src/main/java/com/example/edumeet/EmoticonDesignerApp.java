import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class EmoticonDesignerApp extends Application {

    // Define canvas size and grid properties
    private static final int CANVAS_W = 350;  // Width of the canvas
    private static final int CANVAS_H = 150;  // Height of the canvas
    private static final int DOT_SIZE = 15;   // Dot size (pixel size of each cell)
    private static final int GAP = 2;         // Gap between cells

    private boolean[][] emoticonGrid = new boolean[9][7];  // Grid to hold the boolean values (9x7 grid)

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Create a BorderPane for the layout
        BorderPane root = new BorderPane();

        // Create a Canvas for drawing the emoticon
        Canvas canvas = new Canvas(CANVAS_W, CANVAS_H);
        GraphicsContext g = canvas.getGraphicsContext2D();

        // Draw initial grid
        drawGrid(g);

        // Set up click event to toggle between true/false when clicking a cell
        canvas.setOnMouseClicked(event -> {
            int row = (int) (event.getY() / (DOT_SIZE + GAP));
            int col = (int) (event.getX() / (DOT_SIZE + GAP));

            if (row < 9 && col < 7) { // Check if the click is within bounds
                emoticonGrid[row][col] = !emoticonGrid[row][col]; // Toggle between true/false
                drawGrid(g); // Redraw the grid with updated values
            }
        });

        // Button to output the boolean array
        Button exportButton = new Button("Export Array");
        exportButton.setOnAction(e -> {
            String arrayString = generateArrayString();
            Text outputText = new Text(arrayString);
            root.setBottom(outputText);  // Display the output below the canvas
        });

        // Set up a horizontal layout for buttons
        HBox buttonBox = new HBox(10, exportButton);
        root.setBottom(buttonBox);

        // Set the canvas at the center
        root.setCenter(canvas);

        // Set up the scene and show the window
        Scene scene = new Scene(root, CANVAS_W, CANVAS_H + 50);
        primaryStage.setTitle("Custom Emoticon Designer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Draws the grid and updates the dots based on the boolean array
    private void drawGrid(GraphicsContext g) {
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, CANVAS_W, CANVAS_H);  // Clear canvas

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 7; col++) {
                if (emoticonGrid[row][col]) {  // If the grid cell is true, draw a dot
                    g.setFill(Color.PINK);
                    g.fillOval(col * (DOT_SIZE + GAP), row * (DOT_SIZE + GAP), DOT_SIZE, DOT_SIZE);
                }
            }
        }
    }

    // Generates a string of the boolean array in true/false format
    private String generateArrayString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        for (int row = 0; row < 9; row++) {
            sb.append("    {");
            for (int col = 0; col < 7; col++) {
                sb.append(emoticonGrid[row][col] ? "true" : "false");
                if (col < 6) sb.append(", ");
            }
            sb.append("},\n");
        }
        sb.append("}");
        return sb.toString();
    }
}
