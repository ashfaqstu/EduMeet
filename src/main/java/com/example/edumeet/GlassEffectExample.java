package com.example.edumeet;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class GlassEffectExample extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create a rectangle to represent the glass
        Rectangle glassRectangle = new Rectangle(400, 300);

        // Create a gradient to simulate the glass effect
        LinearGradient glassGradient = new LinearGradient(0, 0, 1, 1, true, null,
                new Stop(0, Color.rgb(255, 255, 255, 0.1)), // Light at the top (very transparent)
                new Stop(1, Color.rgb(255, 255, 255, 0.3)) // Slightly more opaque at the bottom
        );
        glassRectangle.setFill(glassGradient);

        // Add a drop shadow effect to simulate light bending or refraction
        DropShadow shadowEffect = new DropShadow();
        shadowEffect.setBlurType(BlurType.GAUSSIAN);
        shadowEffect.setRadius(15);
        shadowEffect.setOffsetX(10);
        shadowEffect.setOffsetY(10);
        shadowEffect.setColor(Color.rgb(255, 255, 255, 0.5));
        glassRectangle.setEffect(shadowEffect);

        // Create a background to make the rectangle look like a piece of glass
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #333333;"); // Dark background to enhance the glass effect
        root.getChildren().add(glassRectangle);

        // Set the scene
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("JavaFX Glass Effect");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
