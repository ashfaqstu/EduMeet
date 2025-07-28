package com.example.edumeet;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.TextField;
import javafx.application.Platform;

import java.util.*;

public class CommonMatrixDisplay {
    public static String currentPage="courses";
    private static final int CANVAS_W = 200;
    private static final int CANVAS_H = 66;
    private static final int DOT_SIZE = 5; // px
    private static final int GAP = 1; // px
    private static final int COLS = CANVAS_W / (DOT_SIZE + GAP);
    private static final int ROWS = CANVAS_H / (DOT_SIZE + GAP);

    private static final int GLYPH_W = 5;
    private static final int GLYPH_H = 7;

    private static final Color DOT_ON = Color.web("#ff63b9");
    private static final Color BG = Color.BLACK;

    private final SimpleStringProperty bannerText = new SimpleStringProperty("");

    private boolean emoticonAnimating = false;
    private int emoticonIndex = 0;

    @FXML
    private Canvas  canvas;

    @FXML
    private TextField inputField;

    private static final String[] CUTE_EMOTICONS = {
            "a", "b", "c", "d", "e"
    };
    private static final String[] ask_EMOTICONS = {
            "f", "g", "h", "i", "j"
    };
    private static final String[] forum_EMOTICONS = {
            "1", "2", "3", "4", "5"
    };
    private static final String[] class_EMOTICONS = {
            "6", "7", "8", "9", "10"
    };

    private static final Map<Character, boolean[][]> FONT = new HashMap<>();
    private String currentMode = "IDLE";

    private long lastTypingTime = System.currentTimeMillis();
    private static final long IDLE_TIME_LIMIT = 5000;

    private Thread displayThread;


    private static final Map<String, boolean[][]> EMOTICONS = new HashMap<>();

    public CommonMatrixDisplay() {
        this.canvas = new Canvas(CANVAS_W, CANVAS_H);
        buildFont();
        buildEmoticons();
        initialize();
    }

    @FXML
    public void initialize() {

        setRoundedCanvas();

        // Add listener to inputField to capture live text changes
//        inputField.textProperty().addListener((observable, oldText, newText) -> {
//            // Update the banner text in real-time as the user types
//            updateBannerText(newText);
//            lastTypingTime = System.currentTimeMillis();  // Reset idle timer on text input
//        });

        // Start the animation and text display thread
        startTextAndEmoticonThread();
    }

    // Apply rounded corners to the canvas
    private void setRoundedCanvas() {
        Rectangle clip = new Rectangle(0, 0, CANVAS_W, CANVAS_H);
        clip.setArcWidth(40);
        clip.setArcHeight(40);
        canvas.setClip(clip);
    }


    public void updateBannerText(String text) {
        lastTypingTime= System.currentTimeMillis();
        currentMode = "TEXT";
        bannerText.set(text);
        showTextBanner(text);
    }


    private void switchToEmoticon() {
        if ("IDLE".equals(currentMode)) return;

        currentMode = "IDLE"; // Switch to IDLE mode when time elapses
        showEmoticon();
    }


    private void showEmoticon() {
        if (!"IDLE".equals(currentMode)) return;
        String[]emoticons ;
        if(currentPage.equals("ask")){
            emoticons = ask_EMOTICONS;
        }
        else if (currentPage.equals("forum")) {
            emoticons = forum_EMOTICONS;
        }
        else if(currentPage.equals("classes")) {
            emoticons = class_EMOTICONS;
            }
     else {
            emoticons = CUTE_EMOTICONS;
        }
        emoticonIndex = (emoticonIndex + 1) % emoticons.length;

        String emoticon = emoticons[emoticonIndex];
       // System.out.println("Emoticon " + emoticon + " displayed");

        Platform.runLater(() -> {
            GraphicsContext g = canvas.getGraphicsContext2D();
            g.setFill(BG);
            g.fillRect(0, 0, CANVAS_W, CANVAS_H);


            displayCustomEmoticon(g, emoticon,emoticons);
        });
    }


    private void displayCustomEmoticon(GraphicsContext g, String emoticon, String[] emoticons) {

        boolean[][] glyph = EMOTICONS.getOrDefault(emoticon, EMOTICONS.get(emoticons[0]));

        int startX = (CANVAS_W - glyph[0].length * (DOT_SIZE + GAP)) / 2;
        int startY = (CANVAS_H - (glyph.length * (DOT_SIZE + GAP) - GAP)) / 2;

        g.setFill(DOT_ON);
        for (int r = 0; r < glyph.length; r++) {
            for (int c = 0; c < glyph[r].length; c++) {
                if (glyph[r][c]) {
                    double cx = startX + c * (DOT_SIZE + GAP);
                    double cy = startY + r * (DOT_SIZE + GAP);
                    g.fillOval(cx, cy, DOT_SIZE, DOT_SIZE);
                }
            }
        }
    }


    private void showTextBanner(String text) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(BG);
        g.fillRect(0, 0, CANVAS_W, CANVAS_H);

        int bannerCols = text.length() * GLYPH_W;
        int bannerWpx = bannerCols * (DOT_SIZE + GAP) - GAP;
        int startX = (CANVAS_W - bannerWpx) / 2;
        int startY = (CANVAS_H - (GLYPH_H * (DOT_SIZE + GAP) - GAP)) / 2;

        g.setFill(DOT_ON);
        int glyphIdx = 0;
        for (char ch : text.toCharArray()) {
            boolean[][] glyph = FONT.getOrDefault(ch, FONT.get(' '));
            for (int r = 0; r < GLYPH_H; r++) {
                for (int c = 0; c < GLYPH_W; c++) {
                    if (glyph[r][c]) {
                        double cx = startX + (glyphIdx * GLYPH_W + c) * (DOT_SIZE + GAP);
                        double cy = startY + r * (DOT_SIZE + GAP);
                        g.fillOval(cx, cy, DOT_SIZE, DOT_SIZE);
                    }
                }
            }
            glyphIdx++;
        }
    }

    private void showBanner(String text) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(BG);
        g.fillRect(0, 0, CANVAS_W, CANVAS_H);

        if (currentMode.equals("TEXT")) {
            showTextBanner(text);
        } else if (currentMode.equals("IDLE")) {
            showEmoticon();
        }
    }


    private void startTextAndEmoticonThread() {
        displayThread = new Thread(() -> {
            while (true) {

                if (System.currentTimeMillis() - lastTypingTime > IDLE_TIME_LIMIT) {
                    switchToEmoticon();
                }


                if ("TEXT".equals(currentMode)) {
                    String currentText = bannerText.get();
                    Platform.runLater(() -> showTextBanner(currentText));
                } else if ("IDLE".equals(currentMode)) {
                    showEmoticon();
                }

                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
        displayThread.setDaemon(true);
        displayThread.start();
    }


    private void buildFont() {
        put('A', "01110 10001 10001 11111 10001 10001 10001");
        put('B', "11110 10001 11110 10001 10001 10001 11110");
        put('C', "01110 10001 10000 10000 10000 10001 01110");
        put('D', "11110 10001 10001 10001 10001 10001 11110");
        put('E', "11111 10000 11110 10000 10000 10000 11111");
        put('F', "11111 10000 11110 10000 10000 10000 10000");
        put('G', "01110 10001 10000 10111 10001 10001 01110");
        put('H', "10001 10001 11111 10001 10001 10001 10001");
        put('I', "01110 00100 00100 00100 00100 00100 01110");
        put('J', "00111 00010 00010 00010 10010 10010 01100");
        put('K', "10001 10010 10100 11000 10100 10010 10001");
        put('L', "10000 10000 10000 10000 10000 10000 11111");
        put('M', "10001 11011 10101 10101 10001 10001 10001");
        put('N', "10001 10001 11001 10101 10011 10001 10001");
        put('O', "01110 10001 10001 10001 10001 10001 01110");
        put('P', "11110 10001 10001 11110 10000 10000 10000");
        put('Q', "01110 10001 10001 10001 10101 10010 01101");
        put('R', "11110 10001 10001 11110 10100 10010 10001");
        put('S', "01111 10000 10000 01110 00001 00001 11110");
        put('T', "11111 00100 00100 00100 00100 00100 00100");
        put('U', "10001 10001 10001 10001 10001 10001 01110");
        put('V', "10001 10001 10001 10001 10001 01010 00100");
        put('W', "10001 10001 10001 10101 10101 11011 10001");
        put('X', "10001 10001 01010 00100 01010 10001 10001");
        put('Y', "10001 10001 01010 00100 00100 00100 00100");
        put('Z', "11111 00001 00010 00100 01000 10000 11111");
        put(' ', "00000 00000 00000 00000 00000 00000 00000");
        put('0', "01110 10001 10011 10101 11001 10001 01110");
        put('1', "00100 01100 00100 00100 00100 00100 01110");
        put('2', "01110 10001 00001 00010 00100 01000 11111");
        put('3', "01110 10001 00001 00110 00001 10001 01110");
        put('4', "00010 00110 01010 10010 11111 00010 00010");
        put('5', "11111 10000 11110 00001 00001 10001 01110");
        put('6', "00110 01000 10000 11110 10001 10001 01110");
        put('7', "11111 00001 00010 00100 01000 01000 01000");
        put('8', "01110 10001 10001 01110 10001 10001 01110");
        put('9', "01110 10001 10001 01111 00001 00010 01100");
        put('!', "00100 00100 00100 00100 00100 00000 00100");
        put('?', "01110 10001 00001 00010 00100 00000 00100");
        put('.', "00000 00000 00000 00000 00000 00000 00100");
        put(',', "00000 00000 00000 00000 00000 00100 01000");
        put(':', "00000 00100 00000 00000 00100 00000 00000");
        put('-', "00000 00000 00000 01110 00000 00000 00000");
        put('_', "00000 00000 00000 00000 00000 00000 11111");
        put('\'', "00100 00100 00000 00000 00000 00000 00000");
        put('"', "01010 01010 00000 00000 00000 00000 00000");
        put('(', "00010 00100 01000 01000 01000 00100 00010");
        put(')', "01000 00100 00010 00010 00010 00100 01000");
        put('/', "00001 00010 00100 01000 10000 00000 00000");
        put('\\', "10000 01000 00100 00010 00001 00000 00000");
        put('[', "01110 01000 01000 01000 01000 01000 01110");
        put(']', "01110 00010 00010 00010 00010 00010 01110");
        put(':', "00000 00100 00000 00000 00100 00000 00000");
        put(';', "00000 00100 00000 00000 00100 01000 00000");
        put('+', "00000 00100 00100 11111 00100 00100 00000");
        put('=', "00000 11111 00000 11111 00000 00000 00000");
        put('*', "00000 01010 00100 11111 00100 01010 00000");
        put('&', "00100 01010 00100 01101 10010 10010 01101");
        put('%', "11001 11010 00100 01000 10011 01011 00110");
        put('$', "00100 01111 10100 01110 00101 11110 00100");
        put('#', "01010 11111 01010 01010 11111 01010 00000");
        put('@', "01110 10001 10111 10101 10111 10000 01110");
        put('^', "00100 01010 10001 00000 00000 00000 00000");
        put('<', "00010 00100 01000 10000 01000 00100 00010");
        put('>', "01000 00100 00010 00001 00010 00100 01000");
        put('|', "00100 00100 00100 00100 00100 00100 00100");
        put('~', "00000 00000 01010 10101 00000 00000 00000");
        put('`', "00100 01000 00000 00000 00000 00000 00000");
        put('a', "00000 00000 01110 00001 01111 10001 01111");
        put('b', "10000 10000 10110 11001 10001 10001 11110");
        put('c', "00000 00000 01110 10000 10000 10001 01110");
        put('d', "00001 00001 01101 10011 10001 10001 01111");
        put('e', "00000 00000 01110 10001 11111 10000 01110");
        put('f', "00110 01001 01000 11100 01000 01000 01000");
        put('g', "00000 00000 01111 10001 01111 00001 01110");
        put('h', "10000 10000 10110 11001 10001 10001 10001");
        put('i', "00100 00000 01100 00100 00100 00100 01110");
        put('j', "00010 00000 00110 00010 00010 10010 01100");
        put('k', "10000 10000 10010 10100 11000 10100 10010");
        put('l', "01100 00100 00100 00100 00100 00100 01110");
        put('m', "00000 00000 11010 10101 10101 10001 10001");
        put('n', "00000 00000 10110 11001 10001 10001 10001");
        put('o', "00000 00000 01110 10001 10001 10001 01110");
        put('p', "00000 00000 11110 10001 11110 10000 10000");
        put('q', "00000 00000 01111 10001 01111 00001 00001");
        put('r', "00000 00000 10110 11001 10000 10000 10000");
        put('s', "00000 00000 01111 10000 01110 00001 11110");
        put('t', "01000 01000 11100 01000 01000 01001 00110");
        put('u', "00000 00000 10001 10001 10001 10011 01101");
        put('v', "00000 00000 10001 10001 10001 01010 00100");
        put('w', "00000 00000 10001 10001 10101 10101 01010");
        put('x', "00000 00000 10001 01010 00100 01010 10001");
        put('y', "00000 00000 10001 10001 01111 00001 01110");
        put('z', "00000 00000 11111 00010 00100 01000 11111");
    }

    private static void put(char c, String pattern) {
        String[] r = pattern.split(" ");
        boolean[][] m = new boolean[GLYPH_H][GLYPH_W];
        for (int y = 0; y < GLYPH_H; y++)
            for (int x = 0; x < GLYPH_W; x++)
                m[y][x] = r[y].charAt(x) == '1';
        FONT.put(c, m);
    }


    private void buildEmoticons() {
        putEmoticon("a", new boolean[][] {

                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, false, false, false, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, true, true, false, false, false, false, false, false, false, true, true, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, true, false, true, false, false, false, false, false, true, false, true, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, true, false, true, true, false, false, false, true, true, false, true, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, true, false, true, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, true, true, true, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},

        });

        putEmoticon("b", new boolean[][] {
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, true, true, false, false, false, false, false, false, false, true, true, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, true, false, true, false, false, false, false, false, true, false, true, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, true, false, true, true, false, false, false, true, true, false, true, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, true, false, true, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, true, true, true, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
        });
        putEmoticon("f", new boolean[][] {
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, true, false, false, false, true, false, false, false, false, true, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, true, false, false, true, true, false, false, false, false, true, false, false, true, true, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, true, false, true, true, true, false, false, false, false, true, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
        });
        putEmoticon("g", new boolean[][]{
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, true, false, false, false, true, false, false, false, false, true, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, true, false, false, false, true, false, false, false, false, true, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, true, false, false, true, true, false, false, false, false, true, false, false, true, true, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                });
        putEmoticon("1", new boolean[][]
                {
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, true, false, false, false, true, false, false, false, true, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},

                });
        putEmoticon("2", new boolean[][] {
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, true, false, false, false, true, false, false, false, true, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                });
        putEmoticon("6", new boolean[][] {
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, true, false, false, false, true, false, false, false, true, false, false, false, true, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                });
        putEmoticon("7", new boolean[][] {
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, true, true, true, false, false, false, false, false, true, true, true, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, true, false, false, false, true, false, false, false, true, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, true, false, false, false, false, false, true, true, true, false, false, false, false, false, true, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                        {false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false, false},
                });




//        putEmoticon("(•‿•)", new boolean[][] {
//                {false, false, true, true, true, true, true, false, false},
//                {false, true, false, false, true, false, false, true, false},
//                {true, false, true, false, false, false, true, false, true},
//                {true, false, true, true, true, true, true, false, true},
//                {true, false, false, false, false, false, false, false, true},
//                {false, true, true, true, true, true, true, true, false},
//                {false, false, true, false, true, false, false, false, false},
//                {false, false, false, false, false, false, false, false, false}
//        });

        // Add more custom emoticons...
    }

    private static void putEmoticon(String emoticon, boolean[][] pattern) {
        EMOTICONS.put(emoticon, pattern);
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
