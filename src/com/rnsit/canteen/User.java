package com.rnsit.canteen;

/**
 * Base class representing a system user.
 * Demonstrates Encapsulation, Constructors, Inheritance, and Polymorphism.
 */
public class User {

    private String userId;
    private String name;
    private String role;

    public User() {
        this.userId = "U000";
        this.name = "Guest";
        this.role = "USER";
    }

    public User(String userId, String name, String role) {
        this.userId = userId;
        this.name = name;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Method overridden by Student and Admin subclasses to demonstrate Runtime Polymorphism.
     */
    public String getRoleDetails() {
        return "User: " + name + " (" + role + ")";
    }
}
