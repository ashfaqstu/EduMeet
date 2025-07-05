package com.example.edumeet;

public class Course {
    private String courseName;
    private String courseCode;
    private String courseMonth;

    public Course(String courseName, String courseCode, String courseDescription) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.courseMonth = courseDescription;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getMonth() {
        return courseMonth;
    }
}
