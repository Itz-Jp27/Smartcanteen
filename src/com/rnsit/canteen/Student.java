package com.rnsit.canteen;

/**
 * Student class inheriting from User.
 * Demonstrates Inheritance (extends User) and Polymorphism (overrides getRoleDetails).
 */
public class Student extends User {

    private String usn;
    private String department;

    public Student() {
        super("STU-000", "RNSIT Student", "STUDENT");
        this.usn = "1RN25CS000";
        this.department = "CSE";
    }

    public Student(String userId, String name, String usn, String department) throws CanteenException {
        super(userId, name, "STUDENT");
        if (name == null || name.trim().isEmpty()) {
            throw new CanteenException("Student name cannot be empty.");
        }
        if (usn == null || usn.trim().isEmpty()) {
            throw new CanteenException("Student USN cannot be empty.");
        }
        this.usn = usn.trim().toUpperCase();
        this.department = (department == null || department.trim().isEmpty()) ? "General" : department.trim();
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getRoleDetails() {
        return "Student: " + getName() + " | USN: " + usn + " (" + department + ")";
    }
}
