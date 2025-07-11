package com.example.edumeet.models;

import java.util.ArrayList;
import java.util.List;

public class ExamScript {
    public String examScriptId;
    private String createdBy;
    public String topicName;
    private List<Question> questions;
    private boolean isPublic;
    private boolean isResultPublished;

    public ExamScript(String examScriptId) {
        this.examScriptId = examScriptId;
        this.questions = new ArrayList<>();
    }

    public String getExamScriptId() {
        return examScriptId;
    }

    public void setExamScriptId(String examScriptId) {
        this.examScriptId = examScriptId;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public boolean isResultPublished() {
        return isResultPublished;
    }

    public void setResultPublished(boolean isResultPublished) {
        this.isResultPublished = isResultPublished;
    }

    


}
