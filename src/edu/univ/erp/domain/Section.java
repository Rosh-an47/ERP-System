package edu.univ.erp.domain;

import java.time.LocalDate;

public class Section {
    private String sectionId;
    private String courseCode;
    private String instructorId;
    private String dayTime;
    private String room;
    private int capacity;
    private String semester;
    private int year;
    private int currentEnrollment;
    private LocalDate registrationDeadline;
    private LocalDate dropDeadline;

    public Section(String sectionId, String courseCode, String instructorId, String dayTime, String room, int capacity, String semester, int year, int currentEnrollment, LocalDate registrationDeadline, LocalDate dropDeadline){
        this.sectionId = sectionId;
        this.courseCode = courseCode;
        this.instructorId = instructorId;
        this.dayTime = dayTime;
        this.room = room;
        this.capacity = capacity;
        this.semester = semester;
        this.year = year;
        this.currentEnrollment = currentEnrollment;
        this.registrationDeadline = registrationDeadline;
        this.dropDeadline = dropDeadline;
    }

    public String getSectionId() {
        return sectionId;
    }
    public String getCourseCode() {
        return courseCode;
    }
    public String getInstructorId() {
        return instructorId;
    }
    public String getDayTime() {
        return dayTime;
    }
    public String getRoom() {
        return room;
    }
    public int getCapacity() {
        return capacity;
    }
    public String getSemester() {
        return semester;
    }
    public int getYear() {
        return year;
    }
    public int getCurrentEnrollment() {
        return currentEnrollment;
    }
    public LocalDate getRegistrationDeadline() {
        return registrationDeadline;
    }
    public LocalDate getDropDeadline() {
        return dropDeadline;
    }
}