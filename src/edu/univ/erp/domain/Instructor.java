package edu.univ.erp.domain;

public class Instructor {
    private String userId;
    private String fullName;
    private String department;

    public Instructor(String userId, String fullName, String department) {
        this.userId = userId;
        this.fullName = fullName;
        this.department = department;
    }

    public String getUserId() {
        return userId;
    }
    public String getFullName() {
        return fullName;
    }
    public String getDepartment() {
        return department;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public void setDepartment(String department) {
        this.department = department;
    }
}