package com.attendease.model;

public class User {
    private int id;
    private String username;
    private String password;
    private String roles;
    private String fullName;
    private String status;

    public User() {
    }

    public User(int id, String username, String password, String roles, String fullName, String status) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.roles = roles;
        this.fullName = fullName;
        this.status = status;
    }

    public int id() {
        return id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getRoles() {
        return roles;
    }

    public void setRoles(String roles) {
        this.roles = roles;
    }

    public String getRole() {
        return roles;
    }

    public void setRole(String role) {
        this.roles = role;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', fullName='" + fullName +
                "', roles='" + roles + "', status='" + status + "'}";
    }
}
