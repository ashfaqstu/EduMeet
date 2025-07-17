package com.example.edumeet;

import javafx.fxml.FXML;
import javafx.scene.web.WebView;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.html.HtmlRenderer;

public class re {

    @FXML private WebView responseWeb;

    /* one shared flexmark parser / renderer */
    private static final Parser       PARSER   = Parser.builder().build();
    private static final HtmlRenderer RENDERER = HtmlRenderer.builder().build();

    /** called from responseBoxInsert(...) */
    public void setPromptedText(String markdown) {
        String html = RENDERER.render(PARSER.parse(markdown));

        responseWeb.getEngine().loadContent(
                """
                <html>
                  <head>
                    <style>
                      body { font-family: "Segoe UI", "Roboto", sans-serif; margin:0; }
                    </style>
                  </head>
                  <body>%s</body>
                </html>
                """.formatted(html),
                "text/html"
        );
    }
}
