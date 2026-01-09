package edu.univ.erp.util;

import edu.univ.erp.domain.Grade;
import edu.univ.erp.dao.UserDao;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CSVExport {

    public static boolean exportSimpleTranscript(Map<String, String> courseGrades, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            // Write header
            writer.write("SN,Course Code,Course Title,Grade,SGPA\n");

            int sn = 1;
            double totalGradePoints = 0;
            int courseCount = 0;

            for (Map.Entry<String, String> entry : courseGrades.entrySet()) {
                String[] parts = entry.getValue().split("\\|");
                if (parts.length >= 3) {
                    String courseCode = parts[0];
                    String courseTitle = parts[1];
                    String grade = parts[2];

                    writer.write(sn + ",");
                    writer.write(escapeCsv(courseCode) + ",");
                    writer.write(escapeCsv(courseTitle) + ",");
                    writer.write(escapeCsv(grade) + ",");

                    double gradePoint = getGradePoint(grade);
                    if (gradePoint >= 0) {
                        totalGradePoints += gradePoint;
                        courseCount++;
                    }

                    writer.write("\n");
                    sn++;
                }
            }

            double sgpa = courseCount > 0 ? totalGradePoints / courseCount : 0;
            writer.write("\n");
            writer.write("SGPA:," + String.format("%.2f", sgpa) + "\n");

            return true;

        } catch (IOException e) {
            System.err.println("Error exporting transcript: " + e.getMessage());
            return false;
        }
    }

    public static boolean exportInstructorGrades(String fileName, List<edu.univ.erp.domain.Enrollment> enrollments,List<edu.univ.erp.domain.GradeComponent> components, Map<String, Map<String, Double>> studentGrades, Map<String, Double> weightedTotals) {
        try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new FileWriter(fileName))) {

            writer.write("Student ID,Student Name,Roll No,Enrollment ID");
            for (edu.univ.erp.domain.GradeComponent comp : components) {
                writer.write("," + comp.getName());
            }
            writer.write(",Weighted Total,Final Grade\n");

            for (edu.univ.erp.domain.Enrollment enrollment : enrollments) {
                String enrollId = enrollment.getEnrollmentId();
                edu.univ.erp.domain.Student student = UserDao.getStudentProfile(enrollment.getStudentId());
                String studentName = student != null ? student.getFullName() : "Unknown";
                String rollNo = student != null ? student.getRollNo() : "N/A";

                writer.write(enrollment.getStudentId() + ",");
                writer.write(escapeCsv(studentName) + ",");
                writer.write(escapeCsv(rollNo) + ",");
                writer.write(enrollId);

                Map<String, Double> grades = studentGrades.getOrDefault(enrollId, new java.util.HashMap<>());
                for (edu.univ.erp.domain.GradeComponent comp : components) {
                    Double score = grades.get(comp.getComponentId());
                    writer.write("," + (score != null ? score : "N/A"));
                }

                Double total = weightedTotals.get(enrollId);
                if (total != null) {
                    writer.write("," + String.format("%.2f", total));
                    writer.write("," + calculateLetterGrade(total));
                } else {
                    writer.write(",N/A,N/A");
                }
                writer.write("\n");
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error exporting grades: " + e.getMessage());
            return false;
        }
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

    private static double getGradePoint(String grade) {
        if (grade == null || grade.equals("Pending"))
            return -1;

        switch (grade.trim()) {
            case "A+":
                return 10.0;
            case "A":
                return 10.0;
            case "A-":
                return 9.0;
            case "B":
                return 8.0;
            case "B-":
                return 7.0;
            case "C":
                return 6.0;
            case "C-":
                return 5.0;
            case "D":
                return 4.0;
            case "F":
                return 0.0;
            default:
                return -1;
        }
    }

    public static boolean exportTranscript(List<Grade> grades, String fileName,
            String studentName, String rollNo,
            String program, int year) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("UNIVERSITY TRANSCRIPT\n");
            writer.write("Student Name:," + studentName + "\n");
            writer.write("Roll Number:," + rollNo + "\n");
            writer.write("Program:," + program + "\n");
            writer.write("Year:," + year + "\n");
            writer.write("Generated Date:," + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n");
            writer.write("\n");

            writer.write("Course Code,Assessment Component,Score,Final Grade\n");

            for (Grade grade : grades) {
                writer.write("CS101,");
                writer.write(escapeCsv(grade.getComponent()) + ",");
                writer.write(String.format("%.2f", grade.getScore()) + ",");
                writer.write(escapeCsv(grade.getFinalGrade() != null ? grade.getFinalGrade() : "Pending"));
                writer.write("\n");
            }

            return true;

        } catch (IOException e) {
            System.err.println("Error exporting transcript: " + e.getMessage());
            return false;
        }
    }

    private static String escapeCsv(String value) {
        if (value == null)
            return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}