module com.example.edumeet {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires com.almasb.fxgl.all;
    requires java.xml;
    requires java.desktop;
    requires org.json;
    requires org.bytedeco.javacv;
    requires com.google.gson;
    requires okhttp3;
    requires google.genai;


    exports com.example.edumeet;

    opens com.example.edumeet to javafx.fxml;

}