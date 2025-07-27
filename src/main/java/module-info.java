module com.example.edumeet {
    requires transitive javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires com.almasb.fxgl.all;
    requires java.xml;
    requires java.desktop;
    requires transitive org.json;
    requires org.bytedeco.javacv;
    requires com.google.gson;
    requires okhttp3;
    requires google.genai;
    requires javafx.graphics;
    requires flexmark;
    requires flexmark.util;
    requires javafx.web;
    requires org.fife.RSyntaxTextArea;
    requires javafx.swing;
    requires webcam.capture;
    requires jme3.core;
    requires org.lwjgl.opengl;
    requires org.lwjgl.glfw;
    requires javafx.media;
    requires org.bytedeco.opencv;
    requires org.java_websocket;
    requires java.net.http;


    exports com.example.edumeet;
    exports com.example.edumeet.models;

    exports com.example.edumeet.schedule;
    opens com.example.edumeet.schedule to javafx.fxml;

    opens com.example.edumeet to javafx.fxml;
    exports com.example.edumeet.conference;
    opens com.example.edumeet.conference to javafx.fxml;

}