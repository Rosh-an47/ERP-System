package edu.univ.erp.domain;

public class Enrollment {
    private String enrollmentId;
    private String studentId;
    private String sectionId;
    private String status;
    
    public Enrollment(String enrollmentId, String studentId, String sectionId, String status){
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.sectionId = sectionId;
        this.status = status;
    }
    
    public String getEnrollmentId(){ 
        return enrollmentId;
    }
    public String getStudentId(){ 
        return studentId;
    }
    public String getSectionId(){ 
        return sectionId;
    }
    public String getStatus(){ 
        return status;
    }
}