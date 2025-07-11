package com.example.edumeet.models;



public class User{
    String userId;
    String name;
    String password;
    String email;
    String role; // "student", "teacher", "admin"

    public User() {}


    public User(String userId) {
        this.userId = userId;
        
    }
    @Override
    public String toString(){
        return "User{" +
                "userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                '}';
                
    }
    
    public String getUserId() {
        return userId;
    }
    
    public String getName() {
        return name;
    }

    
    public void setName(String name) {
        this.name = name;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }

    
}
