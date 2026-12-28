package edutrack;

/*
 * Name         : ASYRAAF NABIL BIN ISMAIL
 * Matric No.   : S74594
 * Group        : K3
 * Case Study 1 : EduTrack - Student Performance Tracker
 * Parameters   : P1 = 4 (4 Assessment Components)
 *                P2 = 9 (+9 Bonus Marks if highest component >= 80, capped at 100)
 */

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class EduTrack {

    static final int MAX_STUDENTS = 10;
    static final int NUM_COMPONENTS = 4; // 3 + (4 % 3) = 4
    static final double BONUS_MARKS = 9.0; // P2 = 9
    static final double[] WEIGHTS = {0.15, 0.25, 0.30, 0.30};
    static final String[] COMPONENT_NAMES = {"Quiz", "Midterm Test", "Assignment", "Final Project"};

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String[] studentIds = new String[MAX_STUDENTS];
        String[] studentNames = new String[MAX_STUDENTS];
        String[] studentPrograms = new String[MAX_STUDENTS];
        double[][] marks = new double[MAX_STUDENTS][NUM_COMPONENTS];
        double[] finalScores = new double[MAX_STUDENTS];
        String[] grades = new String[MAX_STUDENTS];
        boolean[] bonusApplied = new boolean[MAX_STUDENTS];

        int studentCount = 0;
        int menuChoice = 0;

        do {
            displayMenu();
            System.out.print("Enter your choice (1-6): ");
            while (!sc.hasNextInt()) {
                System.out.print("Invalid choice. Please enter a number between 1 and 6: ");
                sc.next();
            }
            menuChoice = sc.nextInt();
            sc.nextLine(); // Clear buffer

            switch (menuChoice) {
                case 1:
                    if (studentCount == MAX_STUDENTS) {
                        System.out.println("Error: Maximum student limit of " + MAX_STUDENTS + " has been reached.");
                    } else {
                        System.out.print("Enter Student ID (e.g., S70101): ");
                        String id = sc.nextLine();

                        while (id.trim().isEmpty() || searchStudentById(studentIds, studentCount, id) != -1) {
                            System.out.print("Invalid or duplicate Student ID. Please re-enter: ");
                            id = sc.nextLine();
                        }

                        System.out.print("Enter Student Name: ");
                        String name = sc.nextLine();
                        while (name.trim().isEmpty()) {
                            System.out.print("Name cannot be empty. Please re-enter: ");
                            name = sc.nextLine();
                        }

                        System.out.print("Enter Academic Program (e.g., KMA): ");
                        String program = sc.nextLine();
                        while (program.trim().isEmpty()) {
                            System.out.print("Program cannot be empty. Please re-enter: ");
                            program = sc.nextLine();
                        }

                        studentIds[studentCount] = id;
                        studentNames[studentCount] = name;
                        studentPrograms[studentCount] = program;
                        grades[studentCount] = "N/A";
                        studentCount++;

                        System.out.println("Student registered successfully! (Total: " + studentCount + "/" + MAX_STUDENTS + ")");
                    }
                    break;

                case 2:
                    if (studentCount == 0) {
                        System.out.println("No students registered yet. Please register a student first.");
                    } else {
                        System.out.print("Enter Student ID to enter marks: ");
                        String targetId = sc.nextLine();
                        int idx = searchStudentById(studentIds, studentCount, targetId);

                        if (idx == -1) {
                            System.out.println("Error: Student ID not found.");
                        } else {
                            System.out.println("Entering marks for: " + studentNames[idx] + " (" + studentIds[idx] + ")");
                            double maxMark = 0.0;

                            for (int c = 0; c < NUM_COMPONENTS; c++) {
                                double m = getValidatedMark(sc, COMPONENT_NAMES[c]);
                                marks[idx][c] = m;
                                if (m > maxMark) {
                                    maxMark = m;
                                }
                            }
                            sc.nextLine(); // Clear buffer

                            bonusApplied[idx] = (maxMark >= 80.0);
                            finalScores[idx] = calculateFinalScore(marks[idx], WEIGHTS, BONUS_MARKS);
                            grades[idx] = determineGrade(finalScores[idx]);

                            System.out.printf("Marks recorded! Highest Mark: %.2f | Bonus (+9): %s | Final Score: %.2f | Grade: %s%n",
                                    maxMark, (bonusApplied[idx] ? "Yes" : "No"), finalScores[idx], grades[idx]);
                        }
                    }
                    break;

                case 3:
                    if (studentCount == 0) {
                        System.out.println("No student records to display.");
                    } else {
                        displayAllResults(studentIds, studentNames, studentPrograms,
                                marks, finalScores, grades, bonusApplied, studentCount);
                    }
                    break;

                case 4:
                    if (studentCount == 0) {
                        System.out.println("No student records available.");
                    } else {
                        System.out.print("Enter Student ID to search: ");
                        String searchId = sc.nextLine();
                        int foundIdx = searchStudentById(studentIds, studentCount, searchId);

                        if (foundIdx == -1) {
                            System.out.println("Student ID not found.");
                        } else {
                            String g = (grades[foundIdx] == null) ? "N/A" : grades[foundIdx];
                            String st = g.equals("N/A") ? "PENDING" : ((g.equals("D") || g.equals("F")) ? "FAIL" : "PASS");
                            System.out.printf("Found: %s (%s) | Prog: %s | Final: %.2f | Grade: %s (%s)%n",
                                    studentNames[foundIdx], studentIds[foundIdx], studentPrograms[foundIdx],
                                    finalScores[foundIdx], g, st);
                        }

                        double sum = 0.0, highest = finalScores[0], lowest = finalScores[0];
                        int passCount = 0;
                        for (int i = 0; i < studentCount; i++) {
                            sum += finalScores[i];
                            if (finalScores[i] > highest) highest = finalScores[i];
                            if (finalScores[i] < lowest) lowest = finalScores[i];
                            if (finalScores[i] >= 50.0) passCount++;
                        }
                        double avg = sum / studentCount;
                        double passRate = ((double) passCount / studentCount) * 100.0;

                        System.out.println("\n--- CLASS SUMMARY ---");
                        System.out.println("Total Students : " + studentCount);
                        System.out.printf("Class Average  : %.2f%n", avg);
                        System.out.printf("Highest Score  : %.2f%n", highest);
                        System.out.printf("Lowest Score   : %.2f%n", lowest);
                        System.out.printf("Pass Rate      : %d / %d (%.1f%%)%n", passCount, studentCount, passRate);
                    }
                    break;

                case 5:
                    if (studentCount == 0) {
                        System.out.println("No records available to export.");
                    } else {
                        exportReportToFile(studentIds, studentNames, studentPrograms,
                                marks, finalScores, grades, bonusApplied, studentCount);
                    }
                    break;

                case 6:
                    System.out.println("Exiting EduTrack system. Goodbye.");
                    break;

                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 6.");
            }
        } while (menuChoice != 6);

        sc.close();
    }

    // Method 1: Display Main Menu
    public static void displayMenu() {
        System.out.println("\n==========================================");
        System.out.println("   EDUTRACK - STUDENT PERFORMANCE TRACKER ");
        System.out.println("==========================================");
        System.out.println("1. Register Student");
        System.out.println("2. Enter Assessment Marks");
        System.out.println("3. View All Student Results");
        System.out.println("4. Search Student and Class Summary");
        System.out.println("5. Export Report to File");
        System.out.println("6. Exit");
        System.out.println("==========================================");
    }

    // Method 2: Search Student by ID
    public static int searchStudentById(String[] ids, int count, String targetId) {
        for (int i = 0; i < count; i++) {
            if (ids[i].equalsIgnoreCase(targetId)) {
                return i;
            }
        }
        return -1;
    }

    // Method 3: Calculate Final Score (P1 = 4 components, P2 = +9 bonus if max >= 80, cap 100)
    public static double calculateFinalScore(double[] studentMarks, double[] weights, double bonus) {
        double baseScore = 0.0;
        double maxMark = studentMarks[0];

        for (int i = 0; i < studentMarks.length; i++) {
            baseScore += studentMarks[i] * weights[i];
            if (studentMarks[i] > maxMark) {
                maxMark = studentMarks[i];
            }
        }

        double totalScore = baseScore;
        if (maxMark >= 80.0) {
            totalScore += bonus;
        }

        if (totalScore > 100.0) {
            totalScore = 100.0;
        }

        return totalScore;
    }

    // Method 4: Determine Letter Grade
    public static String determineGrade(double finalScore) {
        if (finalScore >= 80.0) {
            return "A";
        } else if (finalScore >= 65.0) {
            return "B";
        } else if (finalScore >= 50.0) {
            return "C";
        } else if (finalScore >= 40.0) {
            return "D";
        } else {
            return "F";
        }
    }

    // Method 5: Display All Student Results
    public static void displayAllResults(String[] ids, String[] names, String[] progs,
                                         double[][] marks, double[] finals, String[] grades,
                                         boolean[] bonus, int count) {
        System.out.println("\n--------------------------------------------------------------------------------------------------");
        System.out.printf("%-8s %-15s %-6s %-7s %-7s %-7s %-7s %-7s %-8s %-6s %-6s%n",
                "ID", "Name", "Prog", "Quiz", "Test", "Assign", "Proj", "Bonus", "Final", "Grade", "Status");
        System.out.println("--------------------------------------------------------------------------------------------------");

        for (int i = 0; i < count; i++) {
            String g = (grades[i] == null) ? "N/A" : grades[i];
            String status = g.equals("N/A") ? "PENDING" : ((g.equals("F") || g.equals("D")) ? "FAIL" : "PASS");
            System.out.printf("%-8s %-15s %-6s %-7.2f %-7.2f %-7.2f %-7.2f %-7s %-8.2f %-6s %-6s%n",
                    ids[i], names[i], progs[i],
                    marks[i][0], marks[i][1], marks[i][2], marks[i][3],
                    (bonus[i] ? "Yes" : "No"), finals[i], g, status);
        }
        System.out.println("--------------------------------------------------------------------------------------------------");
    }

    // Method 6: Read and validate assessment mark (handles non-numeric & out-of-range input)
    public static double getValidatedMark(Scanner sc, String label) {
        double mark = -1;
        while (true) {
            System.out.print("Enter " + label + " mark (0-100): ");
            if (sc.hasNextDouble()) {
                mark = sc.nextDouble();
                if (mark >= 0.0 && mark <= 100.0) {
                    return mark;
                } else {
                    System.out.println("Invalid mark. Please enter a value between 0 and 100.");
                }
            } else {
                System.out.println("Invalid mark. Please enter a numeric value between 0 and 100.");
                sc.next();
            }
        }
    }

    // Method 7: Export formatted performance report to edutrack_report.txt
    public static void exportReportToFile(String[] ids, String[] names, String[] progs,
                                          double[][] marks, double[] finals, String[] grades,
                                          boolean[] bonus, int count) {
        String filename = "edutrack_report.txt";
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            out.println("==============================================================================================");
            out.println("                         EDUTRACK - STUDENT PERFORMANCE REPORT");
            out.println("                   Parameters: P1 = 4 (4 Components) | P2 = 9 (+9 Bonus)");
            out.println("==============================================================================================");
            out.printf("%-8s %-15s %-6s %-7s %-7s %-7s %-7s %-7s %-8s %-6s %-6s%n",
                    "ID", "Name", "Prog", "Quiz", "Test", "Assign", "Proj", "Bonus", "Final", "Grade", "Status");
            out.println("----------------------------------------------------------------------------------------------");

            double sum = 0.0;
            double highest = finals[0];
            String highestName = names[0];
            int passCount = 0;

            for (int i = 0; i < count; i++) {
                String g = (grades[i] == null) ? "N/A" : grades[i];
                String status = g.equals("N/A") ? "PENDING" : ((g.equals("D") || g.equals("F")) ? "FAIL" : "PASS");

                out.printf("%-8s %-15s %-6s %-7.2f %-7.2f %-7.2f %-7.2f %-7s %-8.2f %-6s %-6s%n",
                        ids[i], names[i], progs[i],
                        marks[i][0], marks[i][1], marks[i][2], marks[i][3],
                        (bonus[i] ? "Yes" : "No"), finals[i], g, status);

                sum += finals[i];
                if (finals[i] > highest) {
                    highest = finals[i];
                    highestName = names[i];
                }
                if (finals[i] >= 50.0) {
                    passCount++;
                }
            }

            double avg = sum / count;
            double passRate = ((double) passCount / count) * 100.0;

            out.println("==============================================================================================");
            out.println("CLASS SUMMARY:");
            out.println("Total Students : " + count);
            out.printf("Class Average  : %.2f%n", avg);
            out.printf("Highest Score  : %.2f (%s)%n", highest, highestName);
            out.printf("Passed         : %d / %d (%.1f%%)%n", passCount, count, passRate);
            out.println("==============================================================================================");

            System.out.println("Report successfully exported to " + filename + ".");
        } catch (IOException e) {
            System.out.println("Error exporting report: " + e.getMessage());
        }
    }
}