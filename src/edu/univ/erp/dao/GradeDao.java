package edu.univ.erp.dao;

import java.sql.*;
import edu.univ.erp.domain.*;
import edu.univ.erp.data.DatabaseConnection;
import edu.univ.erp.service.StudentService;
import java.util.*;

public class GradeDao {

    public static boolean createGradeComponent(String sectionId, String name, double weight, Double fullMarks) {
        String sql = "INSERT INTO grade_components (component_id, section_id, name, weight, full_marks) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, generateComponentId());
            stmt.setString(2, sectionId);
            stmt.setString(3, name);
            stmt.setDouble(4, weight);
            if (fullMarks != null)
                stmt.setDouble(5, fullMarks);
            else
                stmt.setNull(5, Types.DECIMAL);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating component: " + e.getMessage());
            return false;
        }
    }

    private static String generateComponentId() {
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT MAX(component_id) FROM grade_components")) {
            if (rs.next() && rs.getString(1) != null) {
                int next = Integer.parseInt(rs.getString(1).substring(1)) + 1;
                return "C" + String.format("%04d", next);
            }
        } catch (SQLException e) {
        }
        return "C0001";
    }

    public static List<GradeComponent> getGradeComponents(String sectionId) {
        List<GradeComponent> components = new ArrayList<>();
        String sql = "SELECT * FROM grade_components WHERE section_id = ? ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Double fullMarks = rs.getObject("full_marks") != null ? rs.getDouble("full_marks") : null;
                components.add(new GradeComponent(
                        rs.getString("component_id"),
                        rs.getString("section_id"),
                        rs.getString("name"),
                        rs.getDouble("weight"),
                        fullMarks));
            }
        } catch (SQLException e) {
        }
        return components;
    }

    public static boolean updateGradeComponent(String componentId, String name, double weight, Double fullMarks) {
        String sql = "UPDATE grade_components SET name = ?, weight = ?, full_marks = ? WHERE component_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setDouble(2, weight);
            if (fullMarks != null)
                stmt.setDouble(3, fullMarks);
            else
                stmt.setNull(3, Types.DECIMAL);
            stmt.setString(4, componentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean updateComponentFullMarks(String componentId, double fullMarks) {
        String sql = "UPDATE grade_components SET full_marks = ? WHERE component_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, fullMarks);
            stmt.setString(2, componentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean deleteGradeComponent(String componentId) {
        String sql = "DELETE FROM grade_components WHERE component_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, componentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static GradeComponent getGradeComponentById(String componentId) {
        String sql = "SELECT * FROM grade_components WHERE component_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, componentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Double fullMarks = rs.getObject("full_marks") != null ? rs.getDouble("full_marks") : null;
                return new GradeComponent(
                        rs.getString("component_id"),
                        rs.getString("section_id"),
                        rs.getString("name"),
                        rs.getDouble("weight"),
                        fullMarks);
            }
        } catch (SQLException e) {
        }
        return null;
    }

    public static boolean enterGrade(String enrollmentId, String componentId, double score) {
        String sql = "INSERT INTO grades (grade_id, enrollment_id, component_id, score, entered_at) VALUES (?, ?, ?, ?, NOW()) ON DUPLICATE KEY UPDATE score = VALUES(score)";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, generateGradeId(conn));
            stmt.setString(2, enrollmentId);
            stmt.setString(3, componentId);
            stmt.setDouble(4, score);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error entering grade: " + e.getMessage());
            return false;
        }
    }

    private static String generateGradeId(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT MAX(grade_id) FROM grades")) {
            if (rs.next() && rs.getString(1) != null) {
                int next = Integer.parseInt(rs.getString(1).substring(1)) + 1;
                return "G" + String.format("%04d", next);
            }
        }
        return "G0001";
    }

    private static List<Grade> getGradesForEnrollment(String enrollmentId) {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection("university_erp");
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                grades.add(new Grade(
                        rs.getString("grade_id"),
                        rs.getString("enrollment_id"),
                        null,
                        rs.getString("component_id"),
                        rs.getDouble("score"),
                        null));
            }
        } catch (SQLException e) {
        }
        return grades;
    }

    public static List<Grade> getStudentGrades(String studentId) {
        List<Grade> allGrades = new ArrayList<>();
        List<Section> sections = EnrollmentDao.getStudentEnrollments(studentId);

        for (Section section : sections) {
            String enrollmentId = EnrollmentDao.getEnrollmentId(studentId, section.getSectionId());
            if (enrollmentId != null) {
                List<Grade> grades = getGradesForEnrollment(enrollmentId);
                for (Grade g : grades) {
                    allGrades.add(new Grade(
                            g.getGradeId(),
                            g.getEnrollmentId(),
                            section.getCourseCode(),
                            g.getComponent(),
                            g.getScore(),
                            g.getFinalGrade()));
                }
            }
        }
        return allGrades;
    }

    public static Map<String, Map<String, Double>> getStudentGradesBySection(String sectionId) {
        Map<String, Map<String, Double>> studentGrades = new HashMap<>();

        List<Enrollment> enrollments = EnrollmentDao.getSectionEnrollments(sectionId);

        for (Enrollment enrollment : enrollments) {
            List<Grade> grades = getGradesForEnrollment(enrollment.getEnrollmentId());

            Map<String, Double> scores = new HashMap<>();
            for (Grade g : grades) {
                scores.put(g.getComponent(), g.getScore());
            }
            studentGrades.put(enrollment.getEnrollmentId(), scores);
        }
        return studentGrades;
    }

    public static Map<String, Double> getStudentWeightedTotals(String sectionId) {
        Map<String, Double> weightedTotals = new HashMap<>();
        List<GradeComponent> components = getGradeComponents(sectionId);
        List<Enrollment> enrollments = EnrollmentDao.getSectionEnrollments(sectionId);

        for (Enrollment enrollment : enrollments) {
            List<Grade> grades = getGradesForEnrollment(enrollment.getEnrollmentId());
            double total = 0;

            for (GradeComponent comp : components) {
                if (comp.getFullMarks() != null) {
                    for (Grade g : grades) {
                        if (g.getComponent().equals(comp.getComponentId())) {
                            double percentage = (g.getScore() / comp.getFullMarks()) * 100;
                            total += (percentage * comp.getWeight()) / 100.0;
                        }
                    }
                }
            }
            weightedTotals.put(enrollment.getEnrollmentId(), total);
        }
        return weightedTotals;
    }

    public static Map<String, String> getStudentFinalGrades(String studentId) {
        Map<String, String> courseGrades = new HashMap<>();
        List<Section> sections = EnrollmentDao.getStudentEnrollments(studentId);

        for (Section section : sections) {
            String title = CourseDao.getCourseTitle(section.getCourseCode());
            String enrollmentId = EnrollmentDao.getEnrollmentId(studentId, section.getSectionId());

            String letterGrade = "Pending";
            if (enrollmentId != null) {
                List<Grade> grades = getGradesForEnrollment(enrollmentId);
                List<GradeComponent> components = getGradeComponents(section.getSectionId());

                double total = 0;
                boolean hasGrades = false;

                for (GradeComponent comp : components) {
                    if (comp.getFullMarks() != null) {
                        for (Grade g : grades) {
                            if (g.getComponent().equals(comp.getComponentId())) {
                                double percentage = (g.getScore() / comp.getFullMarks()) * 100;
                                total += (percentage * comp.getWeight()) / 100.0;
                                hasGrades = true;
                            }
                        }
                    }
                }
                if (hasGrades)
                    letterGrade = calculateLetterGrade(total);
            }
            courseGrades.put(section.getCourseCode(), section.getCourseCode() + "|" + title + "|" + letterGrade);
        }
        return courseGrades;
    }

    public static Map<String, StudentService.CourseGradeInfo> getStudentGradesByCourse(
            String studentId) {
        Map<String, StudentService.CourseGradeInfo> courseGrades = new HashMap<>();
        List<Section> sections = EnrollmentDao.getStudentEnrollments(studentId);

        for (Section section : sections) {
            String title = CourseDao.getCourseTitle(section.getCourseCode());
            StudentService.CourseGradeInfo info = new StudentService.CourseGradeInfo(
                    section.getCourseCode(), title, section.getSectionId());

            String enrollmentId = EnrollmentDao.getEnrollmentId(studentId, section.getSectionId());
            if (enrollmentId != null) {
                List<Grade> grades = getGradesForEnrollment(enrollmentId);
                List<GradeComponent> components = getGradeComponents(section.getSectionId());

                double total = 0;
                boolean hasGrades = false;

                for (GradeComponent comp : components) {
                    Double score = null;
                    for (Grade g : grades) {
                        if (g.getComponent().equals(comp.getComponentId())) {
                            score = g.getScore();
                            break;
                        }
                    }

                    if (score != null) {
                        info.addComponentScore(comp.getName(), score, comp.getFullMarks(), comp.getWeight());
                        if (comp.getFullMarks() != null) {
                            double percentage = (score / comp.getFullMarks()) * 100;
                            total += (percentage * comp.getWeight()) / 100.0;
                            hasGrades = true;
                        }
                    }
                }

                if (hasGrades) {
                    info.setFinalPercentage(total);
                    info.setFinalGrade(calculateLetterGrade(total));
                }
            }
            courseGrades.put(section.getCourseCode(), info);
        }
        return courseGrades;
    }

    private static String calculateLetterGrade(double percentage) {
        if (percentage >= 95)
            return "A+";
        if (percentage >= 80)
            return "A";
        if (percentage >= 70)
            return "A-";
        if (percentage >= 60)
            return "B";
        if (percentage >= 50)
            return "B-";
        if (percentage >= 40)
            return "C";
        if (percentage >= 30)
            return "C-";
        if (percentage >= 25)
            return "D";
        return "F";
    }
}
