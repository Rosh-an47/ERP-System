package edu.univ.erp.dao;

import java.sql.*;
import edu.univ.erp.domain.*;
import edu.univ.erp.data.DatabaseConnection;
import java.util.*;

public class SectionDao {

    public static boolean createSection(String sectionId, String courseCode, String instructorId, String dayTime, String room, int capacity, String semester, int year, java.sql.Date registrationDeadline,java.sql.Date dropDeadline) {

        String sql = "INSERT INTO sections (section_id, course_code, instructor_id, day_time, room, capacity, semester, year, registration_deadline, drop_deadline) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sectionId);
            stmt.setString(2, courseCode);
            stmt.setString(3, instructorId);
            stmt.setString(4, dayTime);
            stmt.setString(5, room);
            stmt.setInt(6, capacity);
            stmt.setString(7, semester);
            stmt.setInt(8, year);
            stmt.setDate(9, registrationDeadline);
            stmt.setDate(10, dropDeadline);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error a creating section: " + e.getMessage());
            return false;
        }
    }

    public static Section getSectionById(String sectionId) {
        String sql = "SELECT * FROM sections WHERE section_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToSection(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting section: " + e.getMessage());
        }
        return null;
    }

    public static List<Section> getAllSections() {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT * FROM sections ORDER BY section_id";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                sections.add(mapResultSetToSection(rs));
            }
        } catch (SQLException e) {
        }
        return sections;
    }

    public static List<Section> getAvailableSections() {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT * FROM sections WHERE current_enrollment < capacity ORDER BY course_code";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                sections.add(mapResultSetToSection(rs));
            }
        } catch (SQLException e) {
        }
        return sections;
    }

    public static List<Section> getInstructorSections(String instructorId) {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT * FROM sections WHERE instructor_id = ? ORDER BY course_code";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, instructorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                sections.add(mapResultSetToSection(rs));
            }
        } catch (SQLException e) {
        }
        return sections;
    }

    public static boolean updateSection(String sectionId, String instructorId, int capacity, String semester,
            int year) {
        String sql = "UPDATE sections SET instructor_id = ?, capacity = ?, semester = ?, year = ? WHERE section_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, instructorId);
            stmt.setInt(2, capacity);
            stmt.setString(3, semester);
            stmt.setInt(4, year);
            stmt.setString(5, sectionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean deleteSection(String sectionId) {
        String sql = "DELETE FROM sections WHERE section_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sectionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static Section mapResultSetToSection(ResultSet rs) throws SQLException {
        java.sql.Date regDate = rs.getDate("registration_deadline");
        java.sql.Date dropDate = rs.getDate("drop_deadline");
        return new Section(
                rs.getString("section_id"),
                rs.getString("course_code"),
                rs.getString("instructor_id"),
                rs.getString("day_time"),
                rs.getString("room"),
                rs.getInt("capacity"),
                rs.getString("semester"),
                rs.getInt("year"),
                rs.getInt("current_enrollment"),
                regDate != null ? regDate.toLocalDate() : null,
                dropDate != null ? dropDate.toLocalDate() : null);
    }

    public static boolean isSectionFull(String sectionId) {
        String sql = "SELECT capacity, current_enrollment FROM sections WHERE section_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("current_enrollment") >= rs.getInt("capacity");
            }
        } catch (SQLException e) {
        }
        return true;
    }
}
