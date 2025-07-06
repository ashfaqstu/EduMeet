package com.example.edumeet;

import javafx.scene.layout.StackPane;

import java.io.IOException;

public interface CoursesEventHandler {

    void onLessonSelected(Course course) throws IOException;
    void onExamSelected(Course course);
    void removeOverlayPane(StackPane pane);
}
