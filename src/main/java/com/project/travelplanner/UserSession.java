package com.project.travelplanner;

public class UserSession {
    private static UserSession instance;
    private String username;

    private UserSession(String username) {
        this.username = username;
    }

    public static void setInstance(String username) {
        instance = new UserSession(username);
    }

    public static UserSession getInstance() {
        return instance;
    }

    public String getUsername() {
        return username;
    }

    public static void cleanUserSession() {
        instance = null;
    }
}