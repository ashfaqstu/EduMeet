module com.example.edumeet {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires com.almasb.fxgl.all;
    requires java.xml;
    requires java.desktop;
    requires transitive org.json;
    requires org.bytedeco.javacv;


    exports com.example.edumeet;
    exports com.example.edumeet.models;

    opens com.example.edumeet to javafx.fxml;

}