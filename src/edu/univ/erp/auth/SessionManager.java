package edu.univ.erp.auth;

import edu.univ.erp.domain.*;
import edu.univ.erp.util.PasswordUtil;
import edu.univ.erp.dao.UserDao;

public class SessionManager {
    private static User currentUser = null;
    private static Student currentStudent = null;
    private static Instructor currentInstructor = null;

    public static void startSession(User user, Student student, Instructor instructor) {
        currentUser = user;
        currentStudent = student;
        currentInstructor = instructor;
        System.out.println("Session started for: " + user.getUsername() + " (" + user.getRole() + ")");
    }

    public static void endSession() {
        if (currentUser != null) {
            System.out.println("Session ended for: " + currentUser.getUsername());
        }
        currentUser = null;
        currentStudent = null;
        currentInstructor = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static Student getCurrentStudent() {
        return currentStudent;
    }
    
    public static Instructor getCurrentInstructor() {
        return currentInstructor;
    }
    
    public static boolean isLoggedIn() {
        if (currentUser != null) {
            return true;
        }
        return false;
    }

    public static boolean hasRole(String role) {
        if (currentUser == null) {
            return false;
        }
        return currentUser.getRole().equals(role);
    }

    public static String changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            System.out.println("Error: No user logged in");
            return "Error: Not logged in";
        }

        String currentHash = currentUser.getPasswordHash();
        
        if (PasswordUtil.verifyPassword(oldPassword, currentHash) == false) {
            System.out.println("Error: Old password is incorrect");
            return "Error: Incorrect old password";
        }

        String newHash = PasswordUtil.hashPassword(newPassword);

        boolean isUpdated = UserDao.updateUserPassword(currentUser.getUserId(), newHash);

        if (isUpdated) {
            currentUser.setPasswordHash(newHash);
            System.out.println("Password changed successfully");
            return "Success: Password changed successfully";
        } else {
            System.out.println("Failed to update password in database");
            return "Error: Failed to update password in database";
        }
    }
}