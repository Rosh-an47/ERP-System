package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.domain.*;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.dao.*;
import edu.univ.erp.util.CSVExport;
import java.util.*;
import java.time.LocalDate;

public class StudentService {

    public static List<Course> getCourseCatalog() {
        if (SessionManager.isLoggedIn() == false) {
            System.err.println("Error: Login is required");
            return new ArrayList<>();
        }
        return CourseDao.getAllCourses();
    }

    public static List<Section> getAvailableSections() {
        if (SessionManager.isLoggedIn() == false) {
            System.err.println("Error: Login is required");
            return new ArrayList<>();
        }
        return SectionDao.getAvailableSections();
    }

    public static List<Section> getMyRegistrations() {
        if (AccessControl.hasRole("STUDENT") == false || SessionManager.getCurrentStudent() == null) {
            System.err.println("Error Student login is required");
            return new ArrayList<>();
        }

        String studentId = SessionManager.getCurrentStudent().getUserId();
        return EnrollmentDao.getStudentEnrollments(studentId);
    }

    public static List<Grade> getMyGrades() {
        if (AccessControl.hasRole("STUDENT") == false || SessionManager.getCurrentStudent() == null) {
            return new ArrayList<>();
        }
        String studentId = SessionManager.getCurrentStudent().getUserId();
        return GradeDao.getStudentGrades(studentId);
    }

    public static Map<String, CourseGradeInfo> getMyGradesByCourse() {
        if (AccessControl.hasRole("STUDENT") == false || SessionManager.getCurrentStudent() == null) {
            return new HashMap<>();
        }

        String studentId = SessionManager.getCurrentStudent().getUserId();
        Map<String, CourseGradeInfo> grades = GradeDao.getStudentGradesByCourse(studentId);
        
        for (CourseGradeInfo info : grades.values()) {
            if (!SystemDao.isGradePublished(info.getSectionId())) {
                info.setFinalGrade("Ongoing");
                info.setFinalPercentage(null);
            }
        }
        
        return grades;
    }

    public static class CourseGradeInfo {
        private String courseCode;
        private String courseTitle;
        private String sectionId;
        private Map<String, ComponentScore> componentScores;
        private String finalGrade;
        private Double finalPercentage;

        public CourseGradeInfo(String courseCode, String courseTitle, String sectionId) {
            this.courseCode = courseCode;
            this.courseTitle = courseTitle;
            this.sectionId = sectionId;
            this.componentScores = new HashMap<>();
        }

        public String getCourseCode() {
            return courseCode;
        }
        public String getCourseTitle() {
            return courseTitle;
        }

        public String getSectionId() {
            return sectionId;
        }

        public Map<String, ComponentScore> getComponentScores() {
            return componentScores;
        }
        public String getFinalGrade() {
            return finalGrade;
        }
        public Double getFinalPercentage() {
            return finalPercentage;
        }
        public void setFinalGrade(String finalGrade) {
            this.finalGrade = finalGrade;
        }
        public void setFinalPercentage(Double finalPercentage) {
            this.finalPercentage = finalPercentage;
        }
        public void addComponentScore(String componentName, double score, Double fullMarks, double weight) {
            ComponentScore newScore = new ComponentScore(componentName, score, fullMarks, weight);
            componentScores.put(componentName, newScore);
        }
    }

    public static class ComponentScore {
        private String name;
        private double score;
        private Double fullMarks;
        private double weight;

        public ComponentScore(String name, double score, Double fullMarks, double weight) {
            this.name = name;
            this.score = score;
            this.fullMarks = fullMarks;
            this.weight = weight;
        }

        public String getName() {
            return name;
        }

        public double getScore() {
            return score;
        }

        public Double getFullMarks() {
            return fullMarks;
        }

        public double getWeight() {
            return weight;
        }
    }

    public static String registerForSection(String sectionId) {
        if (AccessControl.isMaintenanceMode()) {
            if (AccessControl.canModifyData() == false) {
                return "Error: Cannot register during Maintenance Mode";
            }
        }

        if (AccessControl.hasRole("STUDENT") == false) {
            return "Error: Access denied - Student role required";
        }

        if (sectionId == null || sectionId.length() == 0) {
            return "Error: Section Id is required";
        }

        Section section = SectionDao.getSectionById(sectionId);
        if (section == null) {
            return "Error: Section not found";
        }

        LocalDate today = LocalDate.now();
        if (today.isAfter(section.getRegistrationDeadline())) {
            return "Error: Cannot Register (Deadline Passed)";
        }

        String studentId = SessionManager.getCurrentStudent().getUserId();

        List<Section> currentEnrollments = EnrollmentDao.getStudentEnrollments(studentId);
        for (Section enrolledSection : currentEnrollments) {
            if (enrolledSection.getSectionId().equals(sectionId)) {
                return "Error: You are already Enrolled in this Section";
            }
        }

        if (section.getCurrentEnrollment() >= section.getCapacity()) {
            return "Error: Section is full";
        }

        boolean success = EnrollmentDao.enrollStudent(studentId, sectionId);

        if (success) {
            System.out.println("Successfully Registered for: " + sectionId);
            return "Success: Registered for section " + sectionId;
        } else {
            System.err.println("Registration failed for " + sectionId);
            return "Error: Registration failed - Database error";
        }
    }

    public static String dropSection(String sectionId) {
        if (AccessControl.isMaintenanceMode() && AccessControl.canModifyData() == false) {
            return "Error: Cannot drop - System is under maintenance";
        }

        if (AccessControl.hasRole("STUDENT") == false) {
            return "Error: Access denied - Student role required";
        }

        Section section = SectionDao.getSectionById(sectionId);
        if (section == null) {
            return "Error: Section not found";
        }
        LocalDate today = LocalDate.now();
        if (today.isAfter(section.getDropDeadline())) {
            return "Error: Cannot drop(Deadline Passed)";
        }

        String studentId = SessionManager.getCurrentStudent().getUserId();

        List<Section> currentEnrollments = EnrollmentDao.getStudentEnrollments(studentId);
        boolean isEnrolled = false;

        for (Section enrolledSection : currentEnrollments) {
            if (enrolledSection.getSectionId().equals(sectionId)) {
                isEnrolled = true;
                break;
            }
        }

        if (isEnrolled == false) {
            return "Error: Not enrolled in this section";
        }

        boolean success = EnrollmentDao.dropEnrollment(studentId, sectionId);

        if (success) {
            System.out.println("Successfully Dropped: " + sectionId);
            return "Success: Dropped section " + sectionId;
        } 
        else {
            System.err.println("Drop failed for " + studentId);
            return "Error: Drop failed - Database error";
        }
    }

    public static String downloadTranscript(String filePath) {
        if (AccessControl.hasRole("STUDENT") == false) {
            return "Access denied: Student role required";
        }

        String studentId = SessionManager.getCurrentStudent().getUserId();
        String rollNo = SessionManager.getCurrentStudent().getRollNo();

        Map<String, String> finalGrades = GradeDao.getStudentFinalGrades(studentId);

        if (finalGrades.isEmpty()) {
            return "No grades available for transcript";
        }

        String fileName = "transcript_" + rollNo + ".csv";
        if (filePath != null && filePath.length() > 0) {
            fileName = filePath;
        }

        boolean success = CSVExport.exportSimpleTranscript(finalGrades, fileName);

        if (success) {
            return "Transcript downloaded successfully: " + fileName;
        } else {
            return "Error generating transcript";
        }
    }

    public static String generateTimetable() {
        if (SessionManager.getCurrentStudent() == null) {
            return "No timetable available";
        }

        List<Section> enrollments = getMyRegistrations();

        if (enrollments.isEmpty()) {
            return "No courses registered for current semester";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Your Weekly Timetable:\n\n");

        for (Section section : enrollments) {
            sb.append("• ");
            sb.append(section.getCourseCode());
            sb.append(" - ");
            sb.append(section.getDayTime());
            sb.append(" (");
            sb.append(section.getRoom());
            sb.append(")\n");
        }
        return sb.toString();
    }
}
