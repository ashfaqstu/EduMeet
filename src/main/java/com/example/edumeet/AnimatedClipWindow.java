package com.example.edumeet;

import javafx.animation.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class AnimatedClipWindow extends Application {

    /* ───────────── CONFIG ───────────── */
    private static final int    FRAME_COUNT        = 42;     // 1.png … 42.png
    private static final double FRAME_INTERVAL_MS  = 50;     // 20 fps
    private static final double MAX_SCREEN_RATIO   = 0.80;   // ≤ 80 % monitor
    private static final double START_X            = 80;
    private static final double START_Y            = 60;

    /* ───────────── STATE ───────────── */
    private final List<Image> frames = new ArrayList<>(FRAME_COUNT);
    private ImageView pictureView, clipView;
    private Label     msg;
    private Stage     stage;
    private double    dragOffsetX, dragOffsetY;

    /* orbiting windows */
    private final List<Stage> orbitStages = new ArrayList<>();
    private Timeline          orbitAnim;

    /* ───────────── APP ENTRY ───────────── */
    @Override
    public void start(Stage primaryStage) {

        loadFrames();                                  // /removed/1.png … 42.png

        /* ---------- main animated picture ---------- */
        pictureView = new ImageView(frames.get(0));
        pictureView.setPreserveRatio(true);

        clipView = new ImageView(frames.get(0));
        clipView.setPreserveRatio(true);

        /* ---------- UI controls ---------- */
        Button closeBtn = new Button("CLOSE");
        closeBtn.setOnAction(e -> Platform.exit());

        Button orbitBtn = new Button("MAKE ORBIT");    // spawn satellites
        orbitBtn.setOnAction(e -> startOrbit());

        msg = new Label();                             // shows clicks from orbits
        msg.setStyle("-fx-text-fill: white; -fx-font-size: 18;");

        StackPane root = new StackPane(pictureView, msg, orbitBtn, closeBtn);
        StackPane.setAlignment(closeBtn, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(orbitBtn, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(orbitBtn, new Insets(0, 20, 20, 0));
        root.setClip(clipView);                        // silhouette mask
        root.setPickOnBounds(false);                   // ignore transparent area
        root.setStyle("-fx-background-color: white;");

        enableDrag(root, primaryStage);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);

        primaryStage.initStyle(StageStyle.TRANSPARENT);
        primaryStage.setScene(scene);
        primaryStage.setX(START_X);
        primaryStage.setY(START_Y);
        stage = primaryStage;

        fitStageTo(frames.get(0));
        stage.show();

        stage.setOnCloseRequest(e -> {                 // tidy satellites
            orbitStages.forEach(Stage::close);
            if (orbitAnim != null) orbitAnim.stop();
        });

        startFlipTimeline();                           // reversing frame loop
    }

    /* ───────────── LOAD RESOURCES ───────────── */
    private void loadFrames() {
        for (int i = 1; i <= FRAME_COUNT; i++) {
            String path = String.format("/removed/%d.png", i);
            URL url = getClass().getResource(path);
            if (url == null) throw new IllegalStateException("Missing " + path);
            frames.add(new Image(url.toExternalForm()));
        }
    }

    /* ───────────── REVERSE-DIRECTION TIMELINE ───────────── */
    private void startFlipTimeline() {
        IntegerProperty idx = new SimpleIntegerProperty(0);
        IntegerProperty dir = new SimpleIntegerProperty(1);  // +1 forward, -1 back

        Timeline flip = new Timeline(new KeyFrame(Duration.millis(FRAME_INTERVAL_MS), e -> {
            int next = idx.get() + dir.get();
            if (next >= frames.size() || next < 0) {        // turn around at ends
                dir.set(-dir.get());
                next = idx.get() + dir.get();
            }
            idx.set(next);

            Image img = frames.get(next);
            pictureView.setImage(img);
            clipView.setImage(img);
            fitStageTo(img);                                // remove if all same size
        }));
        flip.setCycleCount(Animation.INDEFINITE);
        flip.play();
    }

    /* ───────────── SPAWN & ANIMATE ORBIT WINDOWS ───────────── */
    private void startOrbit() {
        if (!orbitStages.isEmpty()) return;                 // already active

        int    count  = 9;
        double radius = 220;      // distance from head
        double orbW   = 120;
        double orbH   = 120;

        for (int i = 0; i < count; i++) {
            Stage s = new Stage(StageStyle.TRANSPARENT);
            s.initOwner(stage);                            // closes with parent

            ImageView iv = new ImageView(frames.get(0));
            iv.setPreserveRatio(true);
            iv.setFitWidth(orbW);
            iv.setFitHeight(orbH);

            StackPane orbRoot = new StackPane(iv);
            orbRoot.setClip(new Circle(orbW / 2, orbH / 2, orbW / 2)); // circle
            orbRoot.setStyle("-fx-background-color: white;");

            int idx = i + 1;
            orbRoot.setOnMouseClicked(ev -> msg.setText("Clicked orb " + idx));

            Scene sc = new Scene(orbRoot, orbW, orbH, Color.TRANSPARENT);
            s.setScene(sc);
            s.show();

            orbitStages.add(s);
        }

        orbitAnim = new Timeline(new KeyFrame(Duration.millis(40), e -> {
            double centerX = stage.getX() + stage.getWidth() / 2;
            double centerY = stage.getY() + stage.getHeight() / 4;  // approx. head
            double step    = 2 * Math.PI / orbitStages.size();
            double t       = (System.currentTimeMillis() % 4000) / 4000.0 * 2 * Math.PI;

            for (int i = 0; i < orbitStages.size(); i++) {
                Stage s = orbitStages.get(i);
                double a = t + i * step;
                s.setX(centerX + radius * Math.cos(a) - s.getWidth() / 2);
                s.setY(centerY + radius * Math.sin(a) - s.getHeight() / 2);
            }
        }));
        orbitAnim.setCycleCount(Animation.INDEFINITE);
        orbitAnim.play();
    }

    /* ───────────── FIT MAIN WINDOW TO IMAGE ───────────── */
    private void fitStageTo(Image img) {
        Rectangle2D scr = Screen.getPrimary().getVisualBounds();
        double maxW = scr.getWidth()  * MAX_SCREEN_RATIO;
        double maxH = scr.getHeight() * MAX_SCREEN_RATIO;

        double scale = Math.min(1.0,
                Math.min(maxW / img.getWidth(), maxH / img.getHeight()));

        double w = img.getWidth()  * scale;
        double h = img.getHeight() * scale;

        pictureView.setFitWidth(w);
        pictureView.setFitHeight(h);
        clipView.setFitWidth(w);
        clipView.setFitHeight(h);

        stage.setWidth(w);
        stage.setHeight(h);
    }

    /* ───────────── DRAG SUPPORT ───────────── */
    private void enableDrag(StackPane root, Stage stg) {
        root.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            dragOffsetX = e.getSceneX();
            dragOffsetY = e.getSceneY();
        });
        root.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            stg.setX(e.getScreenX() - dragOffsetX);
            stg.setY(e.getScreenY() - dragOffsetY);
        });
    }

    public static void main(String[] args) { launch(); }
}
