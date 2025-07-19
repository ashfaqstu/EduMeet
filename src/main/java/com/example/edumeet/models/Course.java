package com.example.edumeet.models;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private String courseId;
    private String courseName;
    private String courseCode;
    private String courseType; 
    private String courseMonth;
    private String courseYear;
    private List<Lesson> lessons;
    private List<ExamScript> examScriptList = new ArrayList<>();

    public Course(String courseName, String courseCode, String courseMonth, String courseYear) {
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.courseYear = courseYear;
        this.courseMonth = courseMonth;
    }

    public String getCourseId(){
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }
    public String getCourseType() {
        return courseType; // Assuming a default type, can be modified as needed
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }
    public void setCourseType(String courseType) {
        this.courseType = courseType;
    }

    public String getCourseMonth() {
        return courseMonth;
    }

    public void setCourseMonth(String courseMonth) {
        this.courseMonth = courseMonth;
    }

    public String getCourseYear() {
        return courseYear;
    }

    public void setCourseYear(String courseYear) {
        this.courseYear = courseYear;
    }

    public List<Lesson> getLessons() {
        return lessons;
    }

    public void setLessons(List<Lesson> lessons) {
        this.lessons = lessons;
    }

    public List<ExamScript> getExamScriptList() {
        return examScriptList;
    }

    public void setExamScriptList(List<ExamScript> examScriptList) {
        this.examScriptList = examScriptList;
    }

    
}
