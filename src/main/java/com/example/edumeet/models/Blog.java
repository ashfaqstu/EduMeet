package com.example.edumeet.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Blog {
    public String blogId;
    public String blogTitle;
    private String createdBy;
    private LocalDateTime createdAt;
    private String blogContent;
    private List<String> files = new ArrayList<>();
    private List<Comment> comments = new ArrayList<>();

    public Blog(){}

    public Blog(String BlogId) {
        this.blogId = BlogId;
    }


    public String getBlogId() {
        return blogId;
    }


    public void setBlogId(String blogId) {
        this.blogId = blogId;
    }


    public String getBlogTitle() {
        return blogTitle;
    }


    public void setBlogTitle(String blogTitle) {
        this.blogTitle = blogTitle;
    }


    public String getCreatedBy() {
        return createdBy;
    }


    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    public String getBlogContent() {
        return blogContent;
    }


    public void setBlogContent(String blogContent) {
        this.blogContent = blogContent;
    }


    public List<String> getFiles() {
        return files;
    }


    public void setFiles(List<String> files) {
        this.files = files;
    }


    public List<Comment> getComments() {
        return comments;
    }


    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }
    
    

}
