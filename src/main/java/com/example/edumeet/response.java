package com.example.edumeet;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.text.Text;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.net.URL;

public class response {

    @FXML private Text    responseText;
    @FXML private WebView webView;

    /* Markdown → HTML pipeline */
    private static final Parser       PARSER  = Parser.builder().build();
    private static final HtmlRenderer RENDER  =
            HtmlRenderer.builder().escapeHtml(true).build();

    private static final String TEMPLATE;
    static {
        try {
            URL tpl = response.class.getResource("/com/example/edumeet/template.html");
            TEMPLATE = Files.readString(java.nio.file.Path.of(tpl.toURI()),
                    StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new ExceptionInInitializerError("Template load failed: " + ex);
        }
    }

    /* ------------------------------------------------------------------ */

    public void setPromptedText(String rawText) {
        responseText.setText(rawText);                       // optional echo

        // 1 ‑ build final HTML
        final String htmlBody  = RENDER.render(PARSER.parse(rawText));
        final String htmlPage  = TEMPLATE.replace("{{content}}", htmlBody);

        // 2 ‑ guard against 0 × 0 before the first load
        webView.setMinSize(200, 600);
        webView.setPrefSize(200, 200);

        WebEngine engine = webView.getEngine();
        final boolean[] measured = { false };               // mutable flag

        engine.getLoadWorker().stateProperty().addListener((obs, oldS, newS) -> {
            if (newS == Worker.State.SUCCEEDED && !measured[0]) {
                measured[0] = true;                         // only first real page
                Platform.runLater(() -> {
                    // 3a ‑ measure height
                    Object hObj = engine.executeScript("document.documentElement.scrollHeight");
                    double pageHeight = (hObj instanceof Number n ? n.doubleValue() : 200) + 20;

                    // 3b ‑ clear content
                    engine.loadContent("<html></html>");

                    // 4 ‑ apply size based on measurement
                    webView.setMinHeight(pageHeight);
                    webView.setPrefHeight(pageHeight);

                    // 5 ‑ reload the real page (no scroll‑bar this time)
                    Platform.runLater(() -> engine.loadContent(htmlPage, "text/html"));
                });
            }
        });

        /* initial load (step 1 of the sequence) */
        Platform.runLater(() -> engine.loadContent(htmlPage, "text/html"));
    }
}
