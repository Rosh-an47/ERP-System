package edu.univ.erp.dao;

import java.sql.*;
import edu.univ.erp.domain.*;
import edu.univ.erp.util.*;
import edu.univ.erp.data.DatabaseConnection;
import java.util.*;

public class UserDao {

    public static User validateLogin(String username, String plainPassword) {
        String sql = "SELECT user_id, username, role, password_hash, status, last_login, failed_attempts FROM users_auth WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection("university_auth");
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                if ("LOCKED".equals(status)) {
                    throw new RuntimeException(
                            "Login failed: Account is locked, Contact Admin");
                }

                String storedHash = rs.getString("password_hash");
                String userId = rs.getString("user_id");
                int failedAttempts = rs.getInt("failed_attempts");

                if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                    resetFailedAttempts(userId);
                    System.out.println("Login Success User: " + username);
                    return new User(
                            userId,
                            rs.getString("username"),
                            rs.getString("role"),
                            storedHash,
                            status,
                            rs.getString("last_login"));
                } else {
                    incrementFailedAttempts(userId, failedAttempts);
                    int attemptsLeft = 5 - (failedAttempts + 1);
                    if (attemptsLeft <= 0) {
                        throw new RuntimeException("Login failed. Account is now LOCKED. Contact Admin.");
                    }
                    throw new RuntimeException("Incorrect password. Attempts left: " + attemptsLeft);
                }
            } else {
                throw new RuntimeException("Invalid username or password");
            }
        } catch (SQLException e) {
            System.err.println("Error Loggin in: " + e.getMessage());
            throw new RuntimeException("Database error: " + e.getMessage());
        }
    }

    private static void resetFailedAttempts(String userId) {
        String sql = "UPDATE users_auth SET failed_attempts = 0, last_login = CURRENT_TIMESTAMP WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_auth");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error resetting failed attempts: " + e.getMessage());
        }
    }

    private static void incrementFailedAttempts(String userId, int currentAttempts) {
        int newAttempts = currentAttempts + 1;
        String sql = "UPDATE users_auth SET failed_attempts = ? WHERE user_id = ?";
        if (newAttempts >= 5) {
            sql = "UPDATE users_auth SET failed_attempts = ?, status = 'LOCKED' WHERE user_id = ?";
            System.out.println("Account locked for user: " + userId);
        }

        try (Connection conn = DatabaseConnection.getConnection("university_auth");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newAttempts);
            stmt.setString(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error incrementing failed attempts: " + e.getMessage());
        }
    }

    public static boolean unlockUser(String userId) {
        String sql = "UPDATE users_auth SET status = 'ACTIVE', failed_attempts = 0 WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_auth");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error unlocking user: " + e.getMessage());
            return false;
        }
    }

    public static boolean createAuthUser(String userId, String username, String role, String passwordHash) {
        String sql = "INSERT INTO users_auth (user_id, username, role, password_hash, status) VALUES (?, ?, ?, ?, 'ACTIVE')";
        try (Connection conn = DatabaseConnection.getConnection("university_auth");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            stmt.setString(2, username);
            stmt.setString(3, role);
            stmt.setString(4, passwordHash);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating auth user: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateUserPassword(String userId, String passwordHash) {
        String sql = "UPDATE users_auth SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_auth");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, passwordHash);
            stmt.setString(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating password: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteUser(String userId) {
        try {
            Connection authConn = DatabaseConnection.getConnection("university_auth");
            PreparedStatement authStmt = authConn.prepareStatement("DELETE FROM users_auth WHERE user_id = ?");
            authStmt.setString(1, userId);
            authStmt.executeUpdate();
            authConn.close();

            Connection erpConn = DatabaseConnection.getConnection("university_erp");
            PreparedStatement studStmt = erpConn.prepareStatement("DELETE FROM students WHERE user_id = ?");
            studStmt.setString(1, userId);
            studStmt.executeUpdate();

            PreparedStatement instStmt = erpConn.prepareStatement("DELETE FROM instructors WHERE user_id = ?");
            instStmt.setString(1, userId);
            instStmt.executeUpdate();
            erpConn.close();

            return true;
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
            return false;
        }
    }

    public static Student getStudentProfile(String userId) {
        String sql = "SELECT * FROM students WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Student(
                        rs.getString("user_id"),
                        rs.getString("roll_no"),
                        rs.getString("full_name"),
                        rs.getString("program"),
                        rs.getInt("year"));
            }
        } catch (SQLException e) {
            System.err.println("Error geeting the student: " + e.getMessage());
        }
        return null;
    }

    public static boolean createStudentProfile(String userId, String rollNo, String fullName, String program,
            int year) {
        String sql = "INSERT INTO students (user_id, roll_no, full_name, program, year) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            stmt.setString(2, rollNo);
            stmt.setString(3, fullName);
            stmt.setString(4, program);
            stmt.setInt(5, year);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating student profile: " + e.getMessage());
            return false;
        }
    }

    public static Instructor getInstructorProfile(String userId) {
        String sql = "SELECT * FROM instructors WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Instructor(
                        rs.getString("user_id"),
                        rs.getString("full_name"),
                        rs.getString("department"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting instructor: " + e.getMessage());
        }
        return null;
    }

    public static boolean createInstructorProfile(String userId, String fullName, String department) {
        String sql = "INSERT INTO instructors (user_id, employee_id, full_name, department) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            String employeeId = "EMP" + userId.substring(1);
            stmt.setString(1, userId);
            stmt.setString(2, employeeId);
            stmt.setString(3, fullName);
            stmt.setString(4, department);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating instructor profile: " + e.getMessage());
            return false;
        }
    }

    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users_auth ORDER BY role, username";
        try (Connection conn = DatabaseConnection.getConnection("university_auth");
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                users.add(new User(
                        rs.getString("user_id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        "",
                        rs.getString("status"),
                        rs.getString("created_at")));
            }
        } catch (SQLException e) {
            System.err.println("Error getting users: " + e.getMessage());
        }
        return users;
    }

    public static List<Instructor> getAllInstructors() {
        List<Instructor> instructors = new ArrayList<>();
        String sql = "SELECT * FROM instructors ORDER BY full_name";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                instructors.add(new Instructor(
                        rs.getString("user_id"),
                        rs.getString("full_name"),
                        rs.getString("department")));
            }
        } catch (SQLException e) {
            System.err.println("Error getting instructors: " + e.getMessage());
        }
        return instructors;
    }

    public static boolean updateUser(String userId, String username, String fullName, String additionalInfo, String role) {
        try (Connection authConn = DatabaseConnection.getConnection("university_auth")) {
            PreparedStatement stmt = authConn.prepareStatement("UPDATE users_auth SET username = ? WHERE user_id = ?");
            stmt.setString(1, username);
            stmt.setString(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            return false;
        }

        try (Connection erpConn = DatabaseConnection.getConnection("university_erp")) {
            if (role.equals("STUDENT")) {
                String[] parts = additionalInfo.split("\\|");
                if (parts.length >= 3) {
                    PreparedStatement stmt = erpConn.prepareStatement("UPDATE students SET full_name = ?, roll_no = ?, program = ?, year = ? WHERE user_id = ?");
                    stmt.setString(1, fullName);
                    stmt.setString(2, parts[0]);
                    stmt.setString(3, parts[1]);
                    stmt.setInt(4, Integer.parseInt(parts[2]));
                    stmt.setString(5, userId);
                    stmt.executeUpdate();
                }
            } else if (role.equals("INSTRUCTOR")) {
                PreparedStatement stmt = erpConn.prepareStatement("UPDATE instructors SET full_name = ?, department = ? WHERE user_id = ?");
                stmt.setString(1, fullName);
                stmt.setString(2, additionalInfo);
                stmt.setString(3, userId);
                stmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public static int getStudentCountByYear(int year) {
        String sql = "SELECT COUNT(*) FROM students WHERE year = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, year);
            ResultSet rs = stmt.executeQuery();
            if (rs.next())
                return rs.getInt(1);
        } catch (SQLException e) {
        }
        return 0;
    }
}
