package edu.univ.erp.dao;

import java.sql.*;
import edu.univ.erp.domain.*;
import edu.univ.erp.data.DatabaseConnection;
import java.util.*;

public class CourseDao {

    public static boolean createCourse(String code, String title, int credits, String description) {
        String sql = "INSERT INTO courses (code, title, credits, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            stmt.setString(2, title);
            stmt.setInt(3, credits);
            stmt.setString(4, description);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating course: " + e.getMessage());
            return false;
        }
    }

    public static List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY code";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                courses.add(new Course(
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getInt("credits")));
            }
        } catch (SQLException e) {
            System.err.println("Error getting courses: " + e.getMessage());
        }
        return courses;
    }

    public static boolean updateCourse(String courseCode, String title, int credits, String description) {
        String sql = "UPDATE courses SET title = ?, credits = ?, description = ? WHERE code = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, title);
            stmt.setInt(2, credits);
            stmt.setString(3, description);
            stmt.setString(4, courseCode);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean deleteCourse(String courseCode) {
        String sql = "DELETE FROM courses WHERE code = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseCode);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static String getCourseTitle(String courseCode) {
        String sql = "SELECT title FROM courses WHERE code = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseCode);
            ResultSet rs = stmt.executeQuery();
            if (rs.next())
                return rs.getString("title");
        } catch (SQLException e) {
            System.err.println("Error getting title: " + e.getMessage());
        }
        return null;
    }
}
