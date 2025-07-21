package com.example.edumeet.models;

import java.util.ArrayList;
import java.util.List;

public class Question {
    public String questionId;
    private String createdBy;
    private String question;
    private List<String> options = new ArrayList<>();
    private int correctOptionIndex;
    private int userSelectedOptionIndex;
    private String explanation;

    public Question(String questionId) {
        this.questionId = questionId;
    }

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public void setCorrectOptionIndex(int correctOptionIndex) {
        this.correctOptionIndex = correctOptionIndex;
    }
    
    public int getUserSelectedOptionIndex() {
        return userSelectedOptionIndex;
    }

    public void setUserSelectedOptionIndex(int userSelectedOptionIndex) {
        this.userSelectedOptionIndex = userSelectedOptionIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    

}
