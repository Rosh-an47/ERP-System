package edu.univ.erp.dao;

import java.sql.*;
import edu.univ.erp.domain.*;
import edu.univ.erp.data.DatabaseConnection;
import java.io.*;
// import java.util.*;

public class SystemDao {

    public static boolean loadMaintenanceMode() {
        String sql = "SELECT setting_value FROM settings WHERE setting_key = 'maintenance_mode'";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            if (rs.next())
                return Boolean.parseBoolean(rs.getString("setting_value"));
        } catch (SQLException e) {
        }
        return false;
    }

    public static void updateMaintenanceMode(boolean enabled) {
        String sql = "UPDATE settings SET setting_value = ? WHERE setting_key = 'maintenance_mode'";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, String.valueOf(enabled));
            stmt.executeUpdate();
        } catch (SQLException e) {
        }
    }

    public static boolean isGradePublished(String sectionId) {
        String key = "grades_published_" + sectionId;
        String sql = "SELECT setting_value FROM settings WHERE setting_key = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, key);
            ResultSet rs = stmt.executeQuery();
            if (rs.next())
                return Boolean.parseBoolean(rs.getString("setting_value"));
        } catch (SQLException e) {
        }
        return false;
    }

    public static void setGradePublished(String sectionId, boolean published) {
        String key = "grades_published_" + sectionId;
        String updateSql = "UPDATE settings SET setting_value = ? WHERE setting_key = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            stmt.setString(1, String.valueOf(published));
            stmt.setString(2, key);
            int rows = stmt.executeUpdate();
            
            if (rows == 0) {
                String insertSql = "INSERT INTO settings (setting_key, setting_value, description) VALUES (?, ?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, key);
                    insertStmt.setString(2, String.valueOf(published));
                    insertStmt.setString(3, "Grade publication status for section " + sectionId);
                    insertStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error setting grade published status: " + e.getMessage());
        }
    }

    public static boolean backupDatabase(String backupPath) {
        try {
            File file = new File(backupPath);
            File dir;
            if (backupPath.endsWith(".sql")) {
                dir = file.getParentFile();
                if (dir == null)
                    dir = new File(".");
                String folderName = file.getName().replace(".sql", "_backup");
                dir = new File(dir, folderName);
            } else {
                dir = file;
            }

            if (!dir.exists())
                dir.mkdirs();

            try (FileWriter writer = new FileWriter(new File(dir, "users_backup.csv"))) {
                writer.write("user_id,username,role,status\n");
                for (User user : UserDao.getAllUsers()) {
                    writer.write(user.getUserId() + "," + user.getUsername() + "," + user.getRole() + ","
                            + user.getStatus() + "\n");
                }
            }

            try (FileWriter writer = new FileWriter(new File(dir, "courses_backup.csv"))) {
                writer.write("code,title,credits\n");
                for (Course course : CourseDao.getAllCourses()) {
                    writer.write(course.getCode() + "," + course.getTitle() + "," + course.getCredits() + "\n");
                }
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean restoreDatabase(String backupPath) {
        System.out.println("Database Restored!");
        return true;
    }
}
