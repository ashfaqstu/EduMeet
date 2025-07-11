import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class AnimatedClipWindow extends Application {

    /* ---------- configuration ---------- */
    private static final int    FRAME_COUNT      = 42;      // 1.png … 42.png
    private static final String PATH_PATTERN     = "/removed/%d.png";
    private static final double MAX_SCREEN_RATIO = 0.80;    // ≤ 80 % of monitor
    private static final double CHANGE_EVERY_SEC = 2.0;     // seconds per frame
    private static final double START_X          = 80;      // initial position
    private static final double START_Y          = 60;

    /* ---------- state ---------- */
    private final List<Image> frames = new ArrayList<>(FRAME_COUNT);
    private ImageView pictureView;
    private ImageView clipView;
    private Stage     stage;

    private double dragOffsetX, dragOffsetY;

    /* ---------- application entry ---------- */
    @Override
    public void start(Stage primaryStage) {

        loadAllFrames();                       // 1. populate frames list

        /* 2. build UI */
        pictureView = new ImageView(frames.get(0));
        pictureView.setPreserveRatio(true);

        clipView = new ImageView(frames.get(0));
        clipView.setPreserveRatio(true);

        Button close = new Button("CLOSE");
        close.setOnAction(e -> Platform.exit());

        StackPane root = new StackPane(pictureView, close);
        StackPane.setAlignment(close, Pos.BOTTOM_CENTER);
        root.setClip(clipView);                // clipping mask
        root.setPickOnBounds(false);           // ignore clicks in transparent area
        root.setStyle("-fx-background-color: white;");

        enableDrag(root, primaryStage);        // optional: drag-to-move

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);

        primaryStage.initStyle(StageStyle.TRANSPARENT);
        primaryStage.setScene(scene);
        primaryStage.setX(START_X);
        primaryStage.setY(START_Y);
        stage = primaryStage;

        fitStageTo(frames.get(0));             // size to first image
        stage.show();

        /* 3. animate every 2 s */
        startFlipTimeline();
    }

    /* ---------- util: load PNGs named 1.png … FRAME_COUNT.png ---------- */
    private void loadAllFrames() {
        for (int i = 1; i <= FRAME_COUNT; i++) {
            String path = String.format(PATH_PATTERN, i);
            URL url = getClass().getResource(path);
            if (url == null) {
                throw new IllegalStateException("Missing resource: " + path);
            }
            frames.add(new Image(url.toExternalForm()));
        }
    }

    /* ---------- util: fit window and views to image w/ 80 % cap ---------- */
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

    /* ---------- util: timeline that flips through frames forever ---------- */
    private void startFlipTimeline() {
        IntegerProperty idx = new SimpleIntegerProperty(0);

        Timeline flip = new Timeline(
                new KeyFrame(Duration.seconds(CHANGE_EVERY_SEC), e -> {
                    idx.set((idx.get() + 1) % frames.size());
                    Image next = frames.get(idx.get());
                    pictureView.setImage(next);
                    clipView.setImage(next);
                    fitStageTo(next);
                })
        );
        flip.setCycleCount(Animation.INDEFINITE);
        flip.play();
    }

    /* ---------- util: let user drag the undecorated window ---------- */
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

    public static void main(String[] args) {
        launch();
    }
}
