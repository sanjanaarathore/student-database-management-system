import java.sql.Connection;
import java.sql.SQLException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class StudentDatabaseApp {
    public static void main(String[] args) {
        try (Connection connection = DBConnection.getConnection();
             Scanner input = new Scanner(System.in)) {
            registerStudents(input, connection);
            runMenu(input, connection);
        } catch (NoSuchElementException error) {
            System.out.println("Input ended.");
        } catch (SQLException error) {
            if (error.getErrorCode() == 1062) {
                System.out.println("Student ID conflict. Please try again.");
            } else {
                System.out.println("Database error. Check connection settings and tables.");
            }
        }
    }

    private static void registerStudents(Scanner input, Connection connection) throws SQLException {
        int count = readNumber(input, "Enter number of new students: ", 0, Integer.MAX_VALUE);
        for (int i = 0; i < count; i++) {
            System.out.println("\nEnter student details");
            String firstName = readName(input, "First Name: ");
            String lastName = readName(input, "Last Name: ");
            System.out.println("1 - Freshman, 2 - Sophomore, 3 - Junior, 4 - Senior");
            int year = readNumber(input, "Year (1-4): ", 1, 4);

            Student student = new Student(firstName, lastName, year);
            if (student.register(connection)) {
                System.out.println("Student registered successfully.");
                System.out.println("Student ID: " + student.getStudentId());
                chooseCourses(input, connection, student);
            } else {
                System.out.println("No student IDs left for this year.");
            }
        }
    }

    private static Student readStudent(Scanner input, Connection connection) throws SQLException {
        System.out.print("Student ID: ");
        String id = input.nextLine().strip();
        if (!id.matches("[1-4][0-9]{4}")) {
            System.out.println("Enter a five-digit ID starting with 1, 2, 3 or 4.");
            return null;
        }
        Student student = Student.findById(connection, id);
        if (student == null) {
            System.out.println("Student not found.");
        }
        return student;
    }

    private static int readMenuChoice(Scanner input) {
        System.out.println("\n--------------------------------------");
        System.out.println("              MAIN MENU");
        System.out.println("--------------------------------------\n");
        System.out.println("1. View Student Status");
        System.out.println("2. View Tuition Balance");
        System.out.println("3. Pay Tuition");
        System.out.println("4. Enroll in Additional Courses");
        System.out.println("5. View All Students");
        System.out.println("6. Exit");
        return readNumber(input, "\nEnter your choice: ", 1, 6);
    }

    private static void runMenu(Scanner input, Connection connection) throws SQLException {
        while (true) {
            int choice = readMenuChoice(input);
            Student student = null;
            if (choice <= 4) {
                student = readStudent(input, connection);
                if (student == null) {
                    continue;
                }
            }
            switch (choice) {
                case 1:
                    student.showStatus(connection);
                    break;
                case 2:
                    System.out.println("Current balance: $" + student.getTuitionBalance());
                    break;
                case 3:
                    takePayment(input, connection, student);
                    break;
                case 4:
                    chooseCourses(input, connection, student);
                    break;
                case 5:
                    Student.showAllStudents(connection);
                    break;
                case 6:
                    System.out.println("Goodbye.");
                    return;
            }
        }
    }

    private static void takePayment(Scanner input, Connection connection, Student student)
            throws SQLException {
        int balance = student.getTuitionBalance();
        if (balance == 0) {
            System.out.println("No outstanding balance.");
            return;
        }
        System.out.println("Current balance: $" + balance);
        int amount = readNumber(input, "Enter payment amount: ", 1, balance);
        if (!student.payTuition(connection, amount)) {
            System.out.println("Payment not applied. Check the current balance.");
            return;
        }
        System.out.println("Payment successful.");
        System.out.println("Remaining balance: $" + student.getTuitionBalance());
    }

    private static void chooseCourses(Scanner input, Connection connection, Student student)
            throws SQLException {
        String[] courses = Student.getCourses();
        while (true) {
            System.out.println("\nAvailable Courses");
            for (int i = 0; i < courses.length; i++) {
                System.out.println((i + 1) + ". " + courses[i]);
            }
            System.out.println("0. Finish Enrollment");
            int choice = readNumber(input, "Enter choice: ", 0, courses.length);
            if (choice == 0) {
                return;
            }
            if (student.enrollCourse(connection, choice)) {
                System.out.println("Course enrolled successfully.");
                System.out.println("Current balance: $" + student.getTuitionBalance());
            } else {
                System.out.println("Already enrolled in this course.");
            }
        }
    }

    private static int readNumber(Scanner input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int number = Integer.parseInt(input.nextLine().strip());
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException error) {
                System.out.println("Enter a whole number.");
                continue;
            }
            if (min == 0 && max == Integer.MAX_VALUE) {
                System.out.println("Enter zero or more students.");
            } else {
                System.out.println("Enter a number from " + min + " to " + max + ".");
            }
        }
    }

    private static String readName(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = input.nextLine().strip();
            if (name.isBlank() || name.codePointCount(0, name.length()) > 50) {
                System.out.println("Enter 1 to 50 characters.");
            } else if (!name.matches("\\p{L}[\\p{L}\\p{M} .'\u2019\\-]*")) {
                System.out.println("Use letters, spaces, periods, apostrophes or hyphens.");
            } else {
                return name;
            }
        }
    }
}
