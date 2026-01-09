package edu.univ.erp.domain;

public class Grade {
    private String gradeId;
    private String enrollmentId;
    private String courseCode;
    private String component;
    private double score;
    private String finalGrade;
    
    public Grade(String gradeId, String enrollmentId, String courseCode, String component, double score, String finalGrade){
        this.gradeId = gradeId;
        this.enrollmentId = enrollmentId;
        this.courseCode = courseCode;
        this.component = component;
        this.score = score;
        this.finalGrade = finalGrade;
    }
    
    public String getGradeId(){ 
        return gradeId; 
    }
    public String getEnrollmentId(){ 
        return enrollmentId; 
    }
    public String getComponent(){ 
        return component; 
    }
    public String getCourseCode(){ 
        return courseCode; 
    }
    public double getScore(){ 
        return score; 
    }
    public String getFinalGrade(){ 
        return finalGrade; 
    }
}