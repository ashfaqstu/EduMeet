package com.example.edumeet;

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

/*  DotMatrixDino — banner + mini-game on a 200 × 66 px dot-matrix display  */
public class DotMatrixDino extends Application {

    /* ────────────────────────── DOT-MATRIX GEOMETRY ────────────────────────── */
    private static final int CANVAS_W   = 200;
    private static final int CANVAS_H   = 66;
    private static final int DOT_SIZE   = 5;   // px
    private static final int GAP        = 1;   // px
    private static final int COLS = CANVAS_W / (DOT_SIZE + GAP);  // 33
    private static final int ROWS = CANVAS_H / (DOT_SIZE + GAP);  // 11

    private static final int GLYPH_W    = 5;
    private static final int GLYPH_H    = 7;
    private static final int MAX_GLYPHS = 6;

    private static final Color DOT_ON   = Color.web("#ff63b9");
    private static final Color BG       = Color.BLACK;

    /* ──────────────────────── GAME-SPEED TUNING KNOBS ─────────────────────── */
    /* smaller/fewer values  → slower & easier                              */
    /* larger/shorter values → faster & harder                               */
    private static final double PX_PER_FRAME   = 0.40; // scroll speed  (was 1.0)
    private static final int    SPAWN_BASE_GAP = 45;   // min frames between cacti (was 25)
    private static final int    SPAWN_RAND_GAP = 60;   // extra random frames      (was 40)
    private static final double GRAVITY        = 0.18; // pull-down acceleration   (was 0.25)
    private static final double JUMP_IMPULSE   = -2.4; // jump velocity (negative) (was −2.8)
    /* ──────────────────────────────────────────────────────────────────────── */

    private final SimpleStringProperty bannerText = new SimpleStringProperty("");

    /* ────────────────────────── JavaFX entry ────────────────────────────── */
    @Override
    public void start(Stage stage) {

        DotCanvas display = new DotCanvas();

        TextField input = new TextField();
        input.setPromptText("type text (or 'play') …");
        input.setOnAction(e -> {
            String txt = input.getText().trim().toUpperCase();
            if ("PLAY".equals(txt)) {
                display.startGame();
                input.clear();
            } else {
                if (txt.length() > MAX_GLYPHS) txt = txt.substring(0, MAX_GLYPHS);
                bannerText.set(txt);
            }
        });

        bannerText.addListener((o, ov, nv) -> display.showBanner(nv));

        BorderPane root = new BorderPane(display);
        root.setPadding(new Insets(8));
        root.setBottom(input);
        BorderPane.setMargin(input, new Insets(6, 0, 0, 0));

        stage.setScene(new Scene(root, CANVAS_W + 16, CANVAS_H + 50));
        stage.setTitle("Dot-Matrix Dino (slow pace)");
        stage.show();
    }

    /* ─────────────────────────── DotCanvas ─────────────────────────── */
    private static class DotCanvas extends Canvas {

        private final Map<Character, boolean[][]> FONT = new HashMap<>();

        /* -------- game state -------- */
        private boolean playing = false;
        private AnimationTimer loop;
        private double dinoY, velY;
        private final int   GROUND_ROW = ROWS - 1;
        private final int   DINO_X     = 3;          // dino’s left column
        private final List<Double> cacti = new ArrayList<>();
        private final Random rng = new Random();
        private int framesSinceSpawn = 0;

        DotCanvas() {
            super(CANVAS_W, CANVAS_H);
            buildFont();
            showBanner("");
            setOnMouseClicked(e -> {
                if (playing && e.getButton() == MouseButton.PRIMARY
                        && dinoY >= GROUND_ROW - 1)
                    velY = JUMP_IMPULSE;
            });
        }

        /* ════════════════  Banner mode  ════════════════ */
        void showBanner(String text) {
            playing = false;
            if (loop != null) loop.stop();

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
                for (int r = 0; r < GLYPH_H; r++)
                    for (int c = 0; c < GLYPH_W; c++)
                        if (glyph[r][c]) {
                            double cx = startX + (glyphIdx * GLYPH_W + c) * (DOT_SIZE + GAP);
                            double cy = startY + r * (DOT_SIZE + GAP);
                            g.fillOval(cx, cy, DOT_SIZE, DOT_SIZE);
                        }
                glyphIdx++;
            }
        }

        /* ════════════════  Game mode  ════════════════ */
        void startGame() {
            if (playing) return;
            playing = true;

            /* reset */
            cacti.clear();
            framesSinceSpawn = 0;
            dinoY = GROUND_ROW - 1;
            velY  = 0;

            loop = new AnimationTimer() {
                private long last = 0;
                @Override public void handle(long now) {
                    if (last == 0) { last = now; draw(); return; }
                    double dt = (now - last) / 16_666_666.0;
                    update(dt);
                    draw();
                    last = now;
                }
            };
            loop.start();
        }

        private void update(double dt) {
            /* physics */
            velY += GRAVITY * dt;
            dinoY += velY * dt;
            if (dinoY > GROUND_ROW - 1) { dinoY = GROUND_ROW - 1; velY = 0; }

            /* move cacti */
            for (int i = 0; i < cacti.size(); i++)
                cacti.set(i, cacti.get(i) - PX_PER_FRAME * dt);
            if (!cacti.isEmpty() && cacti.get(0) < -1) cacti.remove(0);

            /* spawn */
            framesSinceSpawn++;
            if (framesSinceSpawn > SPAWN_BASE_GAP + rng.nextInt(SPAWN_RAND_GAP)) {
                cacti.add((double) COLS);
                framesSinceSpawn = 0;
            }

            /* collision */
            for (double x : cacti) {
                int col = (int) Math.round(x);
                if (col == DINO_X || col == DINO_X + 1) {
                    if (Math.round(dinoY) >= GROUND_ROW - 1) { crash(); }
                }
            }
        }

        private void crash() {
            loop.stop();
            draw(true);
            PauseTransition pt = new PauseTransition(Duration.seconds(2));
            pt.setOnFinished(e -> showBanner("GAME"));
            pt.play();
            playing = false;
        }

        private void draw() { draw(false); }

        private void draw(boolean redDino) {
            GraphicsContext g = getGraphicsContext2D();
            g.setFill(BG);
            g.fillRect(0, 0, CANVAS_W, CANVAS_H);

            /* ground */
            g.setFill(DOT_ON);
            for (int c = 0; c < COLS; c++)
                g.fillOval(c * (DOT_SIZE + GAP),
                        GROUND_ROW * (DOT_SIZE + GAP),
                        DOT_SIZE, DOT_SIZE);

            /* dino 2×2 */
            g.setFill(redDino ? Color.RED : DOT_ON);
            int row = (int) Math.round(dinoY);
            for (int r = 0; r < 2; r++)
                for (int c = 0; c < 2; c++)
                    g.fillOval((DINO_X + c) * (DOT_SIZE + GAP),
                            (row + r) * (DOT_SIZE + GAP),
                            DOT_SIZE, DOT_SIZE);

            /* cacti 1×3 */
            for (double x : cacti) {
                int col = (int) Math.round(x);
                for (int r = 0; r < 3; r++)
                    g.fillOval(col * (DOT_SIZE + GAP),
                            (GROUND_ROW - r) * (DOT_SIZE + GAP),
                            DOT_SIZE, DOT_SIZE);
            }
        }

        /* ------------ 5×7 uppercase font + digits & space ------------ */
        private void buildFont() {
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

        private void put(char c, String pattern) {
            String[] r = pattern.split(" ");
            boolean[][] m = new boolean[GLYPH_H][GLYPH_W];
            for (int y = 0; y < GLYPH_H; y++)
                for (int x = 0; x < GLYPH_W; x++)
                    m[y][x] = r[y].charAt(x) == '1';
            FONT.put(c, m);
        }
    }

    public static void main(String[] args) { launch(); }
}
