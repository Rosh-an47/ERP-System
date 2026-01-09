package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.domain.*;
import edu.univ.erp.dao.*;
import edu.univ.erp.util.PasswordUtil;
import java.util.List;
import java.sql.Date;

public class AdminService {
    
    public static String createUser(String username, String role, String password, String fullName, String additionalInfo) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        if (username == null || username.trim().isEmpty()) {
            return "Error: Username is required";
        }
        
        if (password == null || password.trim().isEmpty()) {
            return "Error: Password is required";
        }
        
        if (password.length() < 6) {
            return "Error: Password must be at least 6 characters";
        }

        if (role == null || role.trim().isEmpty()) {
            return "Error: Role is required";
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            return "Error: Full name is required";
        }

        String studentProgram = null;
        int studentYear = 0;
        String instructorDepartment = null;

        switch (role) {
            case "STUDENT":
                if (additionalInfo == null) {
                    return "Error: Student requires program and year";
                }
                String[] studentDetails = additionalInfo.split("\\|");
                if (studentDetails.length < 2) {
                    return "Error: Student requires program and year";
                }
                studentProgram = studentDetails[0].trim();
                if (studentProgram.isEmpty()) {
                    return "Error: Program is required for students";
                }
                try {
                    studentYear = Integer.parseInt(studentDetails[1].trim());
                } catch (NumberFormatException ex) {
                    return "Error: Enter a valid calendar year for the student";
                }
                if (studentYear < 2000 || studentYear > 2100) {
                    return "Error: Year must be between 2000 and 2100";
                }
                break;
            case "INSTRUCTOR":
                instructorDepartment = additionalInfo == null ? "" : additionalInfo.trim();
                if (instructorDepartment.isEmpty()) {
                    return "Error: Department is required for instructors";
                }
                break;
            case "ADMIN":
                break;
            default:
                return "Error: Invalid role";
        }

        String userId = generateUserId(role);
        String hashedPassword = PasswordUtil.hashPassword(password);

        boolean authSuccess = UserDao.createAuthUser(userId, username, role, hashedPassword);
        
        if (!authSuccess) {
            return "Error: Username already exists or database error";
        }

        boolean profileSuccess = false;
        String rollNo = "";
        
        switch (role) {
            case "STUDENT":
                rollNo = generateRollNumber(studentYear);
                profileSuccess = UserDao.createStudentProfile(userId, rollNo, fullName, studentProgram, studentYear);
                break;
                
            case "INSTRUCTOR":
                profileSuccess = UserDao.createInstructorProfile(userId, fullName, instructorDepartment);
                break;
                
            case "ADMIN":
                profileSuccess = true;
                break;
                
            default:
                UserDao.deleteUser(userId);
                return "Error: Invalid role";
        }
        
        if (profileSuccess) {
            String successMsg = "User created: " + username + " (" + role + ") - ID: " + userId + " - Name: " + fullName;
            if (role.equals("STUDENT")) {
                successMsg += " - Roll No: " + rollNo;
            }
            return successMsg;
        } else {
            UserDao.deleteUser(userId);
            return "Error: Failed to create user profile";
        }
    }
    
    public static List<User> getAllUsers() {
        if (!AccessControl.hasRole("ADMIN")) {
            return List.of();
        }
        return UserDao.getAllUsers();
    }
    
    public static String deleteUser(String userId) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }
        
        boolean success = UserDao.deleteUser(userId);
        return success ? "User deleted successfully" : "Error: User not found";
    }

    public static String createCourse(String code, String title, int credits, String description) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        if (!code.matches("[A-Z]{3}[0-9]{3}")) {
            return "Error: Course code must be 3 capital letters + 3 numbers (e.g., CSE101)";
        }
        
        if (title == null || title.trim().isEmpty()) {
            return "Error: Course title is required";
        }
        
        if (credits <= 0) {
            return "Error: Credits must be positive";
        }
        
        boolean success = CourseDao.createCourse(code, title, credits, description);
        return success ? "Course created: " + code + " - " + title : "Error: Course code already exists";
    }
    
    public static List<Course> getAllCourses() {
        if (!AccessControl.hasRole("ADMIN")) {
            return List.of();
        }
        return CourseDao.getAllCourses();
    }

    public static String createSection(String sectionId, String courseCode, String instructorId,
            String dayTime, String room, int capacity, String semester, int year,
            Date registrationDeadline, Date dropDeadline) {
        
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        if (registrationDeadline == null || dropDeadline == null) {
            return "Error: Both registration and drop deadlines are required";
        }
        
        if (dropDeadline.before(registrationDeadline)) {
            return "Error: Drop deadline must be after registration deadline";
        }

        if (!sectionId.matches("[A-Z]{3}[0-9]{3}[A-Z]")) {
            return "Error: Section ID must be CourseCode + SectionLetter (e.g., CSE101A)";
        }
        
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return "Error: Course code is required";
        }
        
        if (instructorId == null || instructorId.trim().isEmpty()) {
            return "Error: Instructor ID is required";
        }
        
        if (capacity <= 0) {
            return "Error: Capacity must be positive";
        }
        
        if (year < 2020 || year > 2030) {
            return "Error: Year must be between 2020-2030";
        }
        
        boolean success = SectionDao.createSection(sectionId, courseCode, instructorId, 
                dayTime, room, capacity, semester, year, registrationDeadline, dropDeadline);
        
        return success ? "Section created: " + sectionId + " for " + courseCode : 
               "Error: Section ID exists or invalid course/instructor";
    }
    
    public static List<Section> getAllSections() {
        if (!AccessControl.hasRole("ADMIN")) {
            return List.of();
        }
        return SectionDao.getAllSections();
    }
    
    public static List<Instructor> getAllInstructors() {
        if (!AccessControl.hasRole("ADMIN")) {
            return List.of();
        }
        return UserDao.getAllInstructors();
    }
    
    public static String deleteSection(String sectionId) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        List<Enrollment> enrollments = EnrollmentDao.getSectionEnrollments(sectionId);
        if (!enrollments.isEmpty()) {
            return "Error: Cannot delete section with active enrollments";
        }
        
        boolean success = SectionDao.deleteSection(sectionId);
        return success ? "Success: Section deleted successfully" : "Error: Failed to delete section";
    }

    public static boolean toggleMaintenanceMode() {
        if (!AccessControl.hasRole("ADMIN")) {
            return false;
        }
        
        boolean newMode = !AccessControl.isMaintenanceMode();
        AccessControl.setMaintenanceMode(newMode);
        return true;
    }
    
    public static boolean isMaintenanceMode() {
        return AccessControl.isMaintenanceMode();
    }
    
    public static String getMaintenanceStatus() {
        return AccessControl.isMaintenanceMode() ? "MAINTENANCE MODE: ON" : "MAINTENANCE MODE: OFF";
    }

    private static String generateUserId(String role) {
        String prefix = role.substring(0, 1); // S, I, or A
        long random = (System.currentTimeMillis() / 1000) % 10000;
        return prefix + String.format("%04d", random);
    }

    private static String generateRollNumber(int year) {
        try {
            int count = UserDao.getStudentCountByYear(year);
            int sequence = count + 1;
            return year + String.format("%03d", sequence);
        } catch (Exception e) {
            long random = System.currentTimeMillis() % 1000;
            return year + String.format("%03d", random);
        }
    }

    public static String backupDatabase(String filePath) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }
        
        boolean success = SystemDao.backupDatabase(filePath);
        
        return success ? "Backup completed: " + filePath : "Backup failed";
    }
    
    public static String restoreDatabase(String filePath) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        boolean success = SystemDao.restoreDatabase(filePath);
        return success ? "Restore completed" : "Restore failed";
    }

    public static String getSystemReport() {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Access denied";
        }
        
        List<User> users = getAllUsers();
        List<Course> courses = getAllCourses();
        List<Section> sections = getAllSections();
        List<Instructor> instructors = getAllInstructors();
        
        return String.format(
            "SYSTEM REPORT:\n" +
            "Total Users: %d\n" +
            "Total Courses: %d\n" +
            "Total Sections: %d\n" +
            "Total Instructors: %d\n" +
            "Maintenance Mode: %s",
            users.size(), courses.size(), sections.size(), instructors.size(),
            isMaintenanceMode() ? "ON" : "OFF"
        );
    }

    public static String updateUser(String userId, String username, String fullName, String additionalInfo, String role, String password) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        boolean success = UserDao.updateUser(userId, username, fullName, additionalInfo, role);
        
        if (success && password != null && !password.trim().isEmpty()) {
            if (password.length() < 6) {
                return "Error: Password must be at least 6 characters";
            }
            String hashedPassword = PasswordUtil.hashPassword(password);
            boolean passSuccess = UserDao.updateUserPassword(userId, hashedPassword);
            if (!passSuccess) {
                return "Success: User updated, but failed to update password";
            }
        }
        
        return success ? "Success: User updated successfully" : "Error: Failed to update user";
    }

    public static String updateCourse(String courseCode, String title, int credits, String description) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        boolean success = CourseDao.updateCourse(courseCode, title, credits, description);
        return success ? "Success: Course updated successfully" : "Error: Failed to update course";
    }

    public static String deleteCourse(String courseCode) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        boolean success = CourseDao.deleteCourse(courseCode);
        return success ? "Success: Course deleted successfully" : "Error: Failed to delete course";
    }

    public static String updateSection(String sectionId, String instructorId, int capacity, String semester, int year) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }

        boolean success = SectionDao.updateSection(sectionId, instructorId, capacity, semester, year);
        return success ? "Success: Section updated successfully" : "Error: Failed to update section";
    }

    public static String unlockUser(String userId) {
        if (!AccessControl.hasRole("ADMIN")) {
            return "Error: Admin access required";
        }
        
        boolean success = UserDao.unlockUser(userId);
        return success ? "Success: User account unlocked" : "Error: Failed to unlock user";
    }
}