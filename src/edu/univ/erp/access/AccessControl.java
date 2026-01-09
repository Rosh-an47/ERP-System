package edu.univ.erp.access;

import edu.univ.erp.dao.SystemDao;
import edu.univ.erp.auth.SessionManager;

public class AccessControl {
    private static boolean maintenanceMode = SystemDao.loadMaintenanceMode();
    
    public static boolean isMaintenanceMode() {
        return maintenanceMode;
    }
    
    public static void setMaintenanceMode(boolean enabled) {
        maintenanceMode = enabled;
        SystemDao.updateMaintenanceMode(enabled);
        System.out.println("Maintenance mode upadted to: " + enabled);
    }
    
    public static boolean canModifyData() {
        if (isMaintenanceMode()) {
            return SessionManager.hasRole("ADMIN");
        }
        return SessionManager.isLoggedIn();
    }
    
    public static boolean isUserStudent(String studentId) {
        return SessionManager.getCurrentStudent() != null && SessionManager.getCurrentStudent().getUserId().equals(studentId);
    }
    
    public static boolean isUserInstructor(String instructorId) {
        return SessionManager.getCurrentInstructor() != null && SessionManager.getCurrentInstructor().getUserId().equals(instructorId);
    }
    
    public static boolean hasRole(String role) {
        return SessionManager.hasRole(role);
    }
    
    public static String getMaintenanceMessage() {
        if(isMaintenanceMode()){
            return "System Under Maintenance(Read Only mode)";
        }
        else{
            return "System is Operational";
        }
    }
}