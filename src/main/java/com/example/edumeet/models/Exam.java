package com.example.edumeet.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Exam {
    public String examId;
    public String examScriptId;
    private String userId;
    private List<Integer> answers = new ArrayList<>();
    private int totalQuestions;
    private int correctAnswersCount;
    private int skippedQuestionsCount;
    private int wrongAnswersCount;
    private LocalDateTime createdAt;

    public Exam(String examId) {
        this.examId = examId;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public String getExamScriptId() {
        return examScriptId;
    }

    public void setExamScriptId(String examScriptId) {
        this.examScriptId = examScriptId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<Integer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<Integer> answers) {
        this.answers = answers;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getCorrectAnswersCount() {
        return correctAnswersCount;
    }

    public void setCorrectAnswersCount(int correctAnswersCount) {
        this.correctAnswersCount = correctAnswersCount;
    }

    public int getSkippedQuestionsCount() {
        return skippedQuestionsCount;
    }

    public void setSkippedQuestionsCount(int skippedQuestionsCount) {
        this.skippedQuestionsCount = skippedQuestionsCount;
    }

    public int getWrongAnswersCount() {
        return wrongAnswersCount;
    }

    public void setWrongAnswersCount(int wrongAnswersCount) {
        this.wrongAnswersCount = wrongAnswersCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    

}
