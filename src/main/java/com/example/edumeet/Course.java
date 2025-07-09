package com.example.edumeet;

public class Course {
    private String courseName;
    private String courseCode;
    private String courseMonth;
    private String courseYear;

    public Course(String courseName, String courseCode, String courseMonth, String courseYear) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.courseYear = courseYear;
        this.courseMonth = courseMonth;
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

    public String getYear() {
        return courseYear;
    }
}
