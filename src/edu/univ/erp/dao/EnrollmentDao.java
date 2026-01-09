package edu.univ.erp.dao;

import java.sql.*;
import edu.univ.erp.domain.*;
import edu.univ.erp.data.DatabaseConnection;
import java.util.*;

public class EnrollmentDao {

    public static boolean enrollStudent(String studentId, String sectionId) {
        if (isStudentEnrolled(studentId, sectionId)) {
            System.out.println("Student already enrolled");
            return false;
        }

        if (SectionDao.isSectionFull(sectionId)) {
            System.out.println("Section is full");
            return false;
        }

        String sql = "INSERT INTO enrollments (enrollment_id, student_id, section_id, status) VALUES (?, ?, ?, 'REGISTERED')";
        String updateSection = "UPDATE sections SET current_enrollment = current_enrollment + 1 WHERE section_id = ?";

        try (Connection conn = DatabaseConnection.getConnection("university_erp")) {
            String enrollmentId = generateEnrollmentId(conn);

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, enrollmentId);
            stmt.setString(2, studentId);
            stmt.setString(3, sectionId);
            stmt.executeUpdate();

            PreparedStatement upStmt = conn.prepareStatement(updateSection);
            upStmt.setString(1, sectionId);
            upStmt.executeUpdate();

            return true;
        } catch (SQLException e) {
            System.err.println("Error enrolling: " + e.getMessage());
            return false;
        }
    }

    private static boolean isStudentEnrolled(String studentId, String sectionId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND section_id = ? AND status = 'REGISTERED'";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next())
                return rs.getInt(1) > 0;
        } catch (SQLException e) {
        }
        return false;
    }

    private static String generateEnrollmentId(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM enrollments";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return "ENR" + String.format("%03d", rs.getInt("count") + 1);
            }
        }
        return "ENR001";
    }

    public static boolean dropEnrollment(String studentId, String sectionId) {
        String sql = "UPDATE enrollments SET status = 'DROPPED' WHERE student_id = ? AND section_id = ? AND status = 'REGISTERED'";
        String updateSection = "UPDATE sections SET current_enrollment = current_enrollment - 1 WHERE section_id = ?";

        try (Connection conn = DatabaseConnection.getConnection("university_erp")) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            stmt.setString(2, sectionId);
            int affected = stmt.executeUpdate();

            if (affected > 0) {
                PreparedStatement upStmt = conn.prepareStatement(updateSection);
                upStmt.setString(1, sectionId);
                upStmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error dropping: " + e.getMessage());
        }
        return false;
    }

    public static List<Section> getStudentEnrollments(String studentId) {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT s.* FROM sections s, enrollments e WHERE e.student_id = ? AND e.section_id = s.section_id AND e.status = 'REGISTERED'";

        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                sections.add(SectionDao.mapResultSetToSection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting enrollments: " + e.getMessage());
        }
        return sections;
    }

    public static List<Enrollment> getSectionEnrollments(String sectionId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, e.student_id, e.section_id, e.status FROM enrollments e WHERE e.section_id = ? AND e.status = 'REGISTERED'";

        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                enrollments.add(new Enrollment(
                        rs.getString("enrollment_id"),
                        rs.getString("student_id"),
                        rs.getString("section_id"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            System.err.println("Error getting section enrollments: " + e.getMessage());
        }
        return enrollments;
    }

    public static Enrollment getEnrollmentById(String enrollmentId) {
        String sql = "SELECT * FROM enrollments WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Enrollment(
                        rs.getString("enrollment_id"),
                        rs.getString("student_id"),
                        rs.getString("section_id"),
                        rs.getString("status"));
            }
        } catch (SQLException e) {
        }
        return null;
    }

    public static String getEnrollmentId(String studentId, String sectionId) {
        String sql = "SELECT enrollment_id FROM enrollments WHERE student_id = ? AND section_id = ? AND status = 'REGISTERED'";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next())
                return rs.getString("enrollment_id");
        } catch (SQLException e) {
        }
        return null;
    }
}
