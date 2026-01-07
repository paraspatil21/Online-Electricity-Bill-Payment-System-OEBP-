package com.oebp.model;

public class User {
    private int userId;
    private String name;
    private String username;
    private String password;
    private String section;

    public User() {
    }

    public User(int userId, String name, String username, String password, String section) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.section = section;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }
}
