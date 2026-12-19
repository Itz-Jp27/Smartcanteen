package com.rnsit.canteen;

/**
 * Admin class inheriting from User.
 * Demonstrates Inheritance, Encapsulation, and Polymorphism.
 */
public class Admin extends User {

    private final String passcode;

    public Admin() {
        super("ADM-001", "Canteen Manager", "ADMIN");
        this.passcode = "admin123";
    }

    public Admin(String userId, String name, String passcode) {
        super(userId, name, "ADMIN");
        this.passcode = passcode;
    }

    /**
     * Simple demonstration passcode check for the Admin portal.
     */
    public boolean verifyPasscode(String inputPasscode) {
        return inputPasscode != null && this.passcode.equals(inputPasscode.trim());
    }

    @Override
    public String getRoleDetails() {
        return "Admin: " + getName() + " [Menu & Order Manager]";
    }
}
