package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.domain.*;
import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.dao.*;
import java.util.*;
import java.io.*;

public class InstructorService {

    public static List<Section> getMySections() {
        if (!AccessControl.hasRole("INSTRUCTOR") || SessionManager.getCurrentInstructor() == null) {
            System.out.println("Access Denied!");
            return List.of();
        }

        String instructorId = SessionManager.getCurrentInstructor().getUserId();
        System.out.println("Fetching sections for instructor: " + instructorId);
        return SectionDao.getInstructorSections(instructorId);
    }

    public static List<Enrollment> getSectionEnrollments(String sectionId) {
        if (!AccessControl.hasRole("INSTRUCTOR")) {
            System.out.println("Access denied: Instructor role required");
            return List.of();
        }

        if (!isInstructorSection(sectionId)) {
            System.out.println("Access denied: Section does not belong to instructor");
            return List.of();
        }

        System.out.println("Fetching enrollments for section: " + sectionId);
        return EnrollmentDao.getSectionEnrollments(sectionId);
    }

    public static String createComponent(String sectionId, String name, double weight, Double fullMarks) {
        if (!AccessControl.canModifyData()) {
            if (AccessControl.isMaintenanceMode()) {
                return "Error: System is under maintenance";
            }
            return "Error: Not logged in";
        }

        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied";
        }

        if (!isInstructorSection(sectionId)) {
            return "Error: Access denied";
        }

        if (name == null || name.trim().isEmpty()) {
            return "Error: Component name is required";
        }

        if (weight <= 0 || weight > 100) {
            return "Error: Weight must be between 0 and 100";
        }

        if (fullMarks != null && fullMarks <= 0) {
            return "Error: Full marks must be positive";
        }

        boolean success = GradeDao.createGradeComponent(sectionId, name, weight, fullMarks);

        if (success) {
            return "Success: Component '" + name + "' created with " + weight + "% weight";
        } else {
            return "Error: Failed to create component";
        }
    }

    public static String editComponent(String componentId, String name, double weight, Double fullMarks) {
        if (!AccessControl.canModifyData()) {
            if (AccessControl.isMaintenanceMode()) {
                return "Error: Cannot edit component - System is under maintenance";
            }
            return "Error: Cannot edit component - Not logged in";
        }

        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied - Instructor role required";
        }

        GradeComponent component = GradeDao.getGradeComponentById(componentId);
        if (component == null) {
            return "Error: Component not found";
        }

        if (!isInstructorSection(component.getSectionId())) {
            return "Error: Access denied - Component does not belong to your section";
        }

        if (name == null || name.trim().isEmpty()) {
            return "Error: Component name is required";
        }

        if (weight <= 0 || weight > 100) {
            return "Error: Weight must be between 0 and 100";
        }

        if (fullMarks != null && fullMarks <= 0) {
            return "Error: Full marks must be positive";
        }

        boolean success = GradeDao.updateGradeComponent(componentId, name, weight, fullMarks);

        if (success) {
            return "Success: Component updated";
        } else {
            return "Error: Failed to update component";
        }
    }

    public static String deleteComponent(String componentId) {
        if (!AccessControl.canModifyData()) {
            if (AccessControl.isMaintenanceMode()) {
                return "Error: Cannot delete component - System is under maintenance";
            }
            return "Error: Cannot delete component - Not logged in";
        }

        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied - Instructor role required";
        }

        GradeComponent component = GradeDao.getGradeComponentById(componentId);
        if (component == null) {
            return "Error: Component not found";
        }

        if (!isInstructorSection(component.getSectionId())) {
            return "Error: Access denied - Component does not belong to your section";
        }

        boolean success = GradeDao.deleteGradeComponent(componentId);

        if (success) {
            return "Success: Component deleted";
        } else {
            return "Error: Failed to delete component";
        }
    }

    public static List<GradeComponent> getComponents(String sectionId) {
        if (!AccessControl.hasRole("INSTRUCTOR")) {
            System.out.println("Access denied: Instructor role required");
            return List.of();
        }

        if (!isInstructorSection(sectionId)) {
            System.out.println("Access denied: Section does not belong to instructor");
            return List.of();
        }

        return GradeDao.getGradeComponents(sectionId);
    }

    public static String updateComponentFullMarks(String componentId, double fullMarks) {
        if (!AccessControl.canModifyData()) {
            if (AccessControl.isMaintenanceMode()) {
                return "Error: Cannot update full marks - System is under maintenance";
            }
            return "Error: Cannot update full marks - Not logged in";
        }

        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied - Instructor role required";
        }

        if (fullMarks <= 0) {
            return "Error: Full marks must be positive";
        }

        GradeComponent component = GradeDao.getGradeComponentById(componentId);
        if (component == null) {
            return "Error: Component not found";
        }

        if (!isInstructorSection(component.getSectionId())) {
            return "Error: Access denied - Component does not belong to your section";
        }

        boolean success = GradeDao.updateComponentFullMarks(componentId, fullMarks);

        if (success) {
            return "Success: Full marks updated to " + fullMarks;
        } else {
            return "Error: Failed to update full marks";
        }
    }

    public static String enterGrade(String enrollmentId, String componentId, double score) {
        if (!AccessControl.canModifyData()) {
            if (AccessControl.isMaintenanceMode()) {
                return "Error: Cannot enter grade - System is under maintenance";
            }
            return "Error: Cannot enter grade - Not logged in";
        }

        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied - Instructor role required";
        }

        if (enrollmentId == null || enrollmentId.trim().isEmpty()) {
            return "Error: Enrollment ID is required";
        }

        if (componentId == null || componentId.trim().isEmpty()) {
            return "Error: Component ID is required";
        }

        if (score < 0) {
            return "Error: Score cannot be negative";
        }

        Enrollment enrollment = EnrollmentDao.getEnrollmentById(enrollmentId);
        if (enrollment == null) {
            return "Error: Enrollment not found";
        }

        if (!isInstructorSection(enrollment.getSectionId())) {
            return "Error: Access denied - Section does not belong to instructor";
        }

        GradeComponent component = GradeDao.getGradeComponentById(componentId);
        if (component == null) {
            return "Error: Component not found";
        }

        if (!component.getSectionId().equals(enrollment.getSectionId())) {
            return "Error: Component does not belong to this section";
        }

        if (component.getFullMarks() == null) {
            return "Error: Full marks not set for component '" + component.getName()
                    + "'. Please set full marks first.";
        }

        if (score > component.getFullMarks()) {
            return "Error: Score cannot exceed full marks (" + component.getFullMarks() + ")";
        }

        boolean success = GradeDao.enterGrade(enrollmentId, componentId, score);

        if (success) {
            return "Success: Grade entered - " + score + "/" + component.getFullMarks();
        } else {
            return "Error: Failed to enter grade";
        }
    }

    public static Map<String, Map<String, Double>> getStudentGrades(String sectionId) {
        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return new HashMap<>();
        }

        if (!isInstructorSection(sectionId)) {
            return new HashMap<>();
        }

        return GradeDao.getStudentGradesBySection(sectionId);
    }

    public static Map<String, Double> getStudentWeightedTotals(String sectionId) {
        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return new HashMap<>();
        }

        if (!isInstructorSection(sectionId)) {
            return new HashMap<>();
        }

        return GradeDao.getStudentWeightedTotals(sectionId);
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

    public static String getClassStats(String sectionId) {
        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied - Instructor role required";
        }

        if (!isInstructorSection(sectionId)) {
            return "Error: Access denied - Section does not belong to instructor";
        }

        System.out.println("Computing statistics for section: " + sectionId);

        List<Enrollment> enrollments = EnrollmentDao.getSectionEnrollments(sectionId);

        if (enrollments.isEmpty()) {
            return "No students enrolled in section " + sectionId;
        }

        StringBuilder stats = new StringBuilder();
        stats.append("Class Statistics for Section: ").append(sectionId).append("\n\n");
        stats.append("Total Students Enrolled: ").append(enrollments.size()).append("\n");

        List<GradeComponent> components = GradeDao.getGradeComponents(sectionId);
        if (!components.isEmpty()) {
            stats.append("\nGrade Components:\n");
            for (GradeComponent comp : components) {
                stats.append("  • ").append(comp.getName()).append(": ").append(comp.getWeight()).append("%");
                if (comp.getFullMarks() != null) {
                    stats.append(" (Full Marks: ").append(comp.getFullMarks()).append(")");
                }
                stats.append("\n");
            }
        }

        if (!SystemDao.isGradePublished(sectionId)) {
            stats.append("\n[Grades not assigned yet\n");
            return stats.toString();
        }

        Map<String, Double> weightedTotals = GradeDao.getStudentWeightedTotals(sectionId);
        if (!weightedTotals.isEmpty()) {
            stats.append("\nFinal Grades Calculated: ").append(weightedTotals.size()).append("/")
                    .append(enrollments.size()).append("\n");

            Map<String, Integer> distribution = new HashMap<>();
            for (Double total : weightedTotals.values()) {
                String grade = calculateLetterGrade(total);
                distribution.put(grade, distribution.getOrDefault(grade, 0) + 1);
            }

            stats.append("\nGrade Distribution:\n");
            String[] grades = { "A+", "A", "A-", "B", "B-", "C", "C-", "D", "F" };
            for (String grade : grades) {
                if (distribution.containsKey(grade)) {
                    stats.append("  • ").append(grade).append(": ").append(distribution.get(grade)).append("\n");
                }
            }
        }

        return stats.toString();
    }

    public static String exportGradesCSV(String sectionId, String outputPath) {
        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied - Instructor role required";
        }

        if (!isInstructorSection(sectionId)) {
            return "Error: Access denied - Section does not belong to instructor";
        }

        System.out.println("Exporting grades for section: " + sectionId);

        List<Enrollment> enrollments = EnrollmentDao.getSectionEnrollments(sectionId);
        List<GradeComponent> components = GradeDao.getGradeComponents(sectionId);
        Map<String, Map<String, Double>> studentGrades = GradeDao.getStudentGradesBySection(sectionId);
        Map<String, Double> weightedTotals = GradeDao.getStudentWeightedTotals(sectionId);

        if (enrollments.isEmpty()) {
            return "Error: No students enrolled in section " + sectionId;
        }

        String filename = (outputPath != null && !outputPath.trim().isEmpty()) ? outputPath
                : "grades_" + sectionId + "_" + System.currentTimeMillis() + ".csv";

        boolean success = edu.univ.erp.util.CSVExport.exportInstructorGrades(filename, enrollments, components, studentGrades, weightedTotals);

        if (success) {
            return "Success: Grades exported to " + filename + " (" + enrollments.size() + " students)";
        } else {
            return "Error: Failed to export grades";
        }
    }

    public static String importGradesCSV(String sectionId, String filePath) {
        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied - Instructor role required";
        }

        if (!isInstructorSection(sectionId)) {
            return "Error: Access denied - Section does not belong to instructor";
        }

        List<GradeComponent> dbComponents = GradeDao.getGradeComponents(sectionId);
        Map<String, String> componentNameToId = new HashMap<>();
        for (GradeComponent comp : dbComponents) {
            componentNameToId.put(comp.getName(), comp.getComponentId());
        }

        int gradesUpdated = 0;
        int studentsProcessed = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine();
            if (line == null) {
                return "Error: Empty CSV file";
            }
            String[] headers = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
            Map<Integer, String> columnToComponentId = new HashMap<>();

            for (int i = 0; i < headers.length; i++) {
                String header = headers[i].trim().replace("\"", ""); 
                if (componentNameToId.containsKey(header)) {
                    columnToComponentId.put(i, componentNameToId.get(header));
                }
            }

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                if (values.length <= 3) continue; 

                String enrollmentId = values[3].trim().replace("\"", "");
                
                boolean studentHasUpdates = false;

                for (Map.Entry<Integer, String> entry : columnToComponentId.entrySet()) {
                    int colIndex = entry.getKey();
                    String componentId = entry.getValue();

                    if (colIndex < values.length) {
                        String scoreStr = values[colIndex].trim().replace("\"", "");
                        if (!scoreStr.isEmpty() && !scoreStr.equalsIgnoreCase("N/A")) {
                            try {
                                double score = Double.parseDouble(scoreStr);
                                boolean success = GradeDao.enterGrade(enrollmentId, componentId, score);
                                if (success) {
                                    gradesUpdated++;
                                    studentHasUpdates = true;
                                }
                            } catch (NumberFormatException e) {
                            }
                        }
                    }
                }
                if (studentHasUpdates) {
                    studentsProcessed++;
                }
            }

        } catch (IOException e) {
            return "Error reading file: " + e.getMessage();
        }

        return "Success: Imported " + gradesUpdated + " grades for " + studentsProcessed + " students.";
    }

    public static boolean areGradesPublished(String sectionId) {
        return SystemDao.isGradePublished(sectionId);
    }

    public static String publishGrades(String sectionId) {
        if (!AccessControl.hasRole("INSTRUCTOR")) {
            return "Error: Access denied";
        }
        if (!isInstructorSection(sectionId)) {
            return "Error: Access denied";
        }
        
        SystemDao.setGradePublished(sectionId, true);
        return "Success: Grades have been published for section " + sectionId;
    }

    private static boolean isInstructorSection(String sectionId) {
        if (SessionManager.getCurrentInstructor() == null) {
            return false;
        }

        String instructorId = SessionManager.getCurrentInstructor().getUserId();
        List<Section> mySections = SectionDao.getInstructorSections(instructorId);

        for (Section section : mySections) {
            if (section.getSectionId().equals(sectionId)) {
                return true;
            }
        }

        return false;
    }

    private static Enrollment getEnrollmentById(String enrollmentId) {
        if (SessionManager.getCurrentInstructor() == null) {
            return null;
        }

        String instructorId = SessionManager.getCurrentInstructor().getUserId();
        List<Section> mySections = SectionDao.getInstructorSections(instructorId);

        for (Section section : mySections) {
            List<Enrollment> enrollments = EnrollmentDao.getSectionEnrollments(section.getSectionId());
            for (Enrollment enrollment : enrollments) {
                if (enrollment.getEnrollmentId().equals(enrollmentId)) {
                    return enrollment;
                }
            }
        }
        return null;
    }
}
