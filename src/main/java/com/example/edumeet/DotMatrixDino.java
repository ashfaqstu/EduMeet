import javafx.animation.*;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;

public class DotMatrixDino extends Application {

    /* ───────── banner / canvas geometry ───────── */
    private static final int CANVAS_W   = 200;
    private static final int CANVAS_H   = 66;

    private static final int DOT_SIZE   = 5;
    private static final int GAP        = 1;

    private static final int GLYPH_W    = 5;
    private static final int GLYPH_H    = 7;

    private static final int COLS = CANVAS_W / (DOT_SIZE + GAP);  // 33
    private static final int ROWS = CANVAS_H / (DOT_SIZE + GAP);  // 11

    private static final int MAX_GLYPHS = 6;

    private static final Color DOT_ON   = Color.web("#ff63b9");
    private static final Color BG       = Color.BLACK;

    /* ───────── app state ───────── */
    private final SimpleStringProperty bannerText = new SimpleStringProperty("");

    /* ────────────────────────── JavaFX entry ────────────────────────── */
    @Override
    public void start(Stage stage) {

        DotCanvas display = new DotCanvas();

        TextField field = new TextField();
        field.setPromptText("type text (or 'play') …");
        field.setOnAction(e -> {
            String txt = field.getText().trim().toUpperCase();
            if ("PLAY".equals(txt)) {
                display.startGame();
                field.clear();
            } else {
                if (txt.length() > MAX_GLYPHS) txt = txt.substring(0, MAX_GLYPHS);
                bannerText.set(txt);
            }
        });

        bannerText.addListener((o, ov, nv) -> display.showBanner(nv));

        BorderPane root = new BorderPane(display);
        root.setPadding(new Insets(8));
        root.setBottom(field);
        BorderPane.setMargin(field, new Insets(6, 0, 0, 0));

        stage.setScene(new Scene(root, CANVAS_W + 16, CANVAS_H + 50));
        stage.setTitle("Dot-Matrix Dino (200×66)");
        stage.show();
    }

    /* ───────────────────────── DotCanvas ───────────────────────── */
    private static class DotCanvas extends Canvas {

        /* 5×7 font for A-Z 0-9 space */
        private final Map<Character, boolean[][]> FONT = new HashMap<>();

        /* -------- game state -------- */
        private boolean playing = false;
        private AnimationTimer gameLoop;
        private double  dinoY;              // vertical position (row, double)
        private double  velocityY;
        private final double GRAVITY = 0.25;
        private final int   GROUND_ROW = ROWS - 1;
        private final int   DINO_X = 3;     // column of leftmost dino pixel
        private List<Integer> cacti = new ArrayList<>();
        private final Random rng = new Random();
        private int   framesSinceSpawn = 0;

        DotCanvas() {
            super(CANVAS_W, CANVAS_H);
            buildFont();
            showBanner("");
            setOnMouseClicked(e -> {
                if (playing && e.getButton() == MouseButton.PRIMARY && dinoY >= GROUND_ROW - 1)
                    velocityY = -2.8;       // jump impulse
            });
        }

        /* ═════════ banner mode ═════════ */
        void showBanner(String text) {
            playing = false;
            if (gameLoop != null) gameLoop.stop();
            GraphicsContext g = getGraphicsContext2D();
            g.setFill(BG);
            g.fillRect(0, 0, CANVAS_W, CANVAS_H);

            if (text == null) text = "";
            int bannerCols = text.length() * GLYPH_W;
            int bannerWpx  = bannerCols * (DOT_SIZE + GAP) - GAP;
            int startX = (CANVAS_W - bannerWpx) / 2;
            int startY = (CANVAS_H - (GLYPH_H * (DOT_SIZE + GAP) - GAP)) / 2;

            g.setFill(DOT_ON);
            int glyphIdx = 0;
            for (char ch : text.toCharArray()) {
                boolean[][] glyph = FONT.getOrDefault(ch, FONT.get(' '));
                for (int row = 0; row < GLYPH_H; row++)
                    for (int col = 0; col < GLYPH_W; col++)
                        if (glyph[row][col]) {
                            double cx = startX + (glyphIdx * GLYPH_W + col) * (DOT_SIZE + GAP);
                            double cy = startY + row * (DOT_SIZE + GAP);
                            g.fillOval(cx, cy, DOT_SIZE, DOT_SIZE);
                        }
                glyphIdx++;
            }
        }

        /* ═════════ game mode ═════════ */
        void startGame() {
            if (playing) return;
            playing = true;

            /* reset game variables */
            cacti.clear();
            framesSinceSpawn = 0;
            dinoY = GROUND_ROW - 1;
            velocityY = 0;

            gameLoop = new AnimationTimer() {
                private long last = 0;
                @Override public void handle(long now) {
                    if (last == 0) { last = now; drawGame(); return; }
                    double dt = (now - last) / 16_666_666.0; // ~60 fps → 1 unit/frame
                    updateGame(dt);
                    drawGame();
                    last = now;
                }
            };
            gameLoop.start();
        }

        private void updateGame(double dt) {
            /* physics */
            velocityY += GRAVITY * dt;
            dinoY += velocityY * dt;
            if (dinoY > GROUND_ROW - 1) { dinoY = GROUND_ROW - 1; velocityY = 0; }

            /* move cacti */
            for (int i = 0; i < cacti.size(); i++)
                cacti.set(i, cacti.get(i) - 1);
            if (!cacti.isEmpty() && cacti.get(0) < -1) cacti.remove(0);

            /* spawn new cactus */
            framesSinceSpawn++;
            if (framesSinceSpawn > 25 + rng.nextInt(40)) {
                cacti.add(COLS);
                framesSinceSpawn = 0;
            }

            /* collision detection */
            for (int x : cacti) {
                if (x == DINO_X || x == DINO_X + 1) {
                    if (Math.round(dinoY) >= GROUND_ROW - 1) { gameOver(); }
                }
            }
        }

        private void gameOver() {
            gameLoop.stop();
            drawGame(true);                // draw one last frame (red)
            PauseTransition pt = new PauseTransition(Duration.seconds(2));
            pt.setOnFinished(e -> showBanner("GAME"));
            pt.play();
            playing = false;
        }

        private void drawGame() { drawGame(false); }

        private void drawGame(boolean crashed) {
            GraphicsContext g = getGraphicsContext2D();
            g.setFill(BG);
            g.fillRect(0, 0, CANVAS_W, CANVAS_H);

            /* ground line */
            g.setFill(DOT_ON);
            for (int col = 0; col < COLS; col++)
                g.fillOval(col * (DOT_SIZE + GAP),
                        GROUND_ROW * (DOT_SIZE + GAP),
                        DOT_SIZE, DOT_SIZE);

            /* dino (2×2 block) */
            Color dinoColor = crashed ? Color.RED : DOT_ON;
            g.setFill(dinoColor);
            int dRow = (int) Math.round(dinoY);
            for (int r = 0; r < 2; r++)
                for (int c = 0; c < 2; c++)
                    g.fillOval((DINO_X + c) * (DOT_SIZE + GAP),
                            (dRow + r) * (DOT_SIZE + GAP),
                            DOT_SIZE, DOT_SIZE);

            /* cacti (1×3 vertical column) */
            for (int x : cacti) {
                for (int r = 0; r < 3; r++) {
                    int row = GROUND_ROW - r;
                    g.fillOval(x * (DOT_SIZE + GAP),
                            row * (DOT_SIZE + GAP),
                            DOT_SIZE, DOT_SIZE);
                }
            }
        }

        /* ---------- build 5×7 font (A-Z 0-9 space) ---------- */
        private void buildFont() {
            /* helper to append glyphs: 7 rows of 5 chars each, space-separated */
            put('A', "01110 10001 10001 11111 10001 10001 10001");
            put('B', "11110 10001 11110 10001 10001 10001 11110");
            put('C', "01110 10001 10000 10000 10000 10001 01110");
            put('D', "11110 10001 10001 10001 10001 10001 11110");
            put('E', "11111 10000 10000 11110 10000 10000 11111");
            put('F', "11111 10000 10000 11110 10000 10000 10000");
            put('G', "01110 10001 10000 10111 10001 10001 01110");
            put('H', "10001 10001 10001 11111 10001 10001 10001");
            put('I', "11111 00100 00100 00100 00100 00100 11111");
            put('J', "00111 00010 00010 00010 10010 10010 01100");
            put('K', "10001 10010 10100 11000 10100 10010 10001");
            put('L', "10000 10000 10000 10000 10000 10000 11111");
            put('M', "10001 11011 10101 10101 10001 10001 10001");
            put('N', "10001 11001 10101 10011 10001 10001 10001");
            put('O', "01110 10001 10001 10001 10001 10001 01110");
            put('P', "11110 10001 10001 11110 10000 10000 10000");
            put('Q', "01110 10001 10001 10001 10101 10010 01101");
            put('R', "11110 10001 10001 11110 10100 10010 10001");
            put('S', "01110 10001 10000 01110 00001 10001 01110");
            put('T', "11111 00100 00100 00100 00100 00100 00100");
            put('U', "10001 10001 10001 10001 10001 10001 01110");
            put('V', "10001 10001 10001 10001 01010 01010 00100");
            put('W', "10001 10001 10001 10101 10101 11011 10001");
            put('X', "10001 10001 01010 00100 01010 10001 10001");
            put('Y', "10001 10001 01010 00100 00100 00100 00100");
            put('Z', "11111 00001 00010 00100 01000 10000 11111");
            put('0', "01110 10001 10011 10101 11001 10001 01110");
            put('1', "00100 01100 00100 00100 00100 00100 01110");
            put('2', "01110 10001 00001 00010 00100 01000 11111");
            put('3', "11110 00001 00001 01110 00001 00001 11110");
            put('4', "00010 00110 01010 10010 11111 00010 00010");
            put('5', "11111 10000 10000 11110 00001 00001 11110");
            put('6', "01110 10000 10000 11110 10001 10001 01110");
            put('7', "11111 00001 00010 00100 01000 01000 01000");
            put('8', "01110 10001 10001 01110 10001 10001 01110");
            put('9', "01110 10001 10001 01111 00001 00001 01110");
            put(' ', "00000 00000 00000 00000 00000 00000 00000");
        }

        private void put(char c, String rows) {
            String[] r = rows.split(" ");
            boolean[][] m = new boolean[GLYPH_H][GLYPH_W];
            for (int y = 0; y < GLYPH_H; y++)
                for (int x = 0; x < GLYPH_W; x++)
                    m[y][x] = r[y].charAt(x) == '1';
            FONT.put(c, m);
        }
    }

    public static void main(String[] args) { launch(); }
}
