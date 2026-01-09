package edu.univ.erp.domain;

public class Student {
    private String userId;
    private String rollNo;
    private String fullName;
    private String program;
    private int year;

    public Student(String userId, String rollNo, String fullName, String program, int year) {
        this.userId = userId;
        this.rollNo = rollNo;
        this.fullName = fullName;
        this.program = program;
        this.year = year;
    }

    public String getUserId() {
        return userId;
    }
    public String getRollNo() {
        return rollNo;
    }
    public String getFullName() {
        return fullName;
    }
    public String getProgram() {
        return program;
    }
    public int getYear() {
        return year;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public void setProgram(String program) {
        this.program = program;
    }
    public void setYear(int year) {
        this.year = year;
    }
}