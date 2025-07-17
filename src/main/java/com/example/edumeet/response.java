package com.example.edumeet;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.text.Text;
import javafx.scene.web.WebView;

import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.net.URL;

public class ResponseController {

    @FXML private Text    responseText;
    @FXML private WebView webView;

    /* one shared parser/renderer is enough */
    private static final Parser PARSER       = Parser.builder().build();
    private static final HtmlRenderer RENDER = HtmlRenderer.builder().escapeHtml(true).build();

    private static final String TEMPLATE;

    static {
        try {
            URL tpl = ResponseController.class
                    .getResource("/com/example/edumeet/template.html");
            TEMPLATE = Files.readString(
                    java.nio.file.Path.of(tpl.toURI()),
                    StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new ExceptionInInitializerError("Template load failed: " + ex);
        }
    }

    /** Call this just like before, but pass *plain text* or Markdown */
    public void setPromptedText(String rawText) {

        responseText.setText(rawText);      // still show the raw text somewhere

        /* 1 convert Markdown -> HTML */
        String htmlBody = RENDER.render(PARSER.parse(rawText));

        /* 2 inject into template */
        String htmlPage = TEMPLATE.replace("{{content}}", htmlBody);

        /* 3 load after layout so WebView size isn’t 0 × 0 */
        Platform.runLater(() ->
                webView.getEngine().loadContent(htmlPage, "text/html"));
    }
}
