package com.example.edumeet;
import com.vladsch.flexmark.parser.Parser;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ScrollEvent;
import javafx.scene.text.Text;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import com.vladsch.flexmark.html.HtmlRenderer;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class AskResponseController {

    @FXML private Text responseText;
    @FXML private WebView webView;


    private Parser       parser;
    private HtmlRenderer renderer;

    private static final String TEMPLATE = loadTemplate();

    private static String loadTemplate() {
        try (InputStream in = AskResponseController.class
                .getResourceAsStream("template.html")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new ExceptionInInitializerError("template.html not found: " + ex);
        }
    }



    public void redirectScroll(ScrollPane scrollPane) {
        webView.addEventFilter(ScrollEvent.SCROLL, e -> {
            if (e.getDeltaY() == 0 && e.getDeltaX() == 0) return;     // nothing to do
            double height   = scrollPane.getContent().getBoundsInLocal().getHeight();
            double width    = scrollPane.getContent().getBoundsInLocal().getWidth();
            double vDelta   = e.getDeltaY() / height;                 // normalize
            double hDelta   = e.getDeltaX() / width;

            /* Adjust the scroll bar values (clamped 0‥1) */
            scrollPane.setVvalue(clamp(scrollPane.getVvalue() - vDelta));
            scrollPane.setHvalue(clamp(scrollPane.getHvalue() - hDelta));
            e.consume();                                              // stop WebView
        });
    }
    private static double clamp(double v) { return Math.max(0, Math.min(1, v)); }
    public void setPromptedText(String rawText) {



        responseText.setVisible(false);
        responseText.setManaged(false);

        int x=1;
        try {
            //if (x==1 )throw new Exception();
            if (parser == null) {
                parser = Parser.builder().build();
                renderer = HtmlRenderer.builder().escapeHtml(true).build();

            }
            String htmlBody = renderer.render(parser.parse(rawText));
            String htmlPage = TEMPLATE.replace("{{content}}", htmlBody);


            webView.setMinSize(700, 20);
            webView.setPrefSize(700, 20);
            String cssUrl = AskResponseController.class.getResource("robot.css").toExternalForm();   // NEW
            webView.getEngine().setUserStyleSheetLocation(cssUrl);
            WebEngine engine = webView.getEngine();
            final boolean[] measured = {false};

            engine.getLoadWorker().stateProperty().addListener((obs, oldS, newS) -> {
                if (newS == Worker.State.SUCCEEDED && !measured[0]) {
                    measured[0] = true;
                    Platform.runLater(() -> {

                        Object hObj = engine.executeScript(
                                "document.documentElement.scrollHeight");
                        double pageHeight = (hObj instanceof Number n)
                                ? n.doubleValue()
                                : 20;


                        engine.loadContent("<html></html>");


                        webView.setMinHeight(pageHeight);
                        webView.setPrefHeight(pageHeight);

                        Platform.runLater(
                                () -> engine.loadContent(htmlPage, "text/html"));
                    });
                }
            });

            /* 1st load */
            Platform.runLater(() -> engine.loadContent(htmlPage, "text/html"));


        } catch (Exception e) {
            responseText.setText(rawText);
            responseText.setStyle("-fx-text-fill: #e39eec;");
            responseText.setVisible(true);
            responseText.setManaged(true);
            webView.setVisible(false);
            webView.setManaged(false);
            System.out.println("jj");
        }
    }
}
