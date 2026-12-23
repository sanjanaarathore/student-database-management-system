import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class Student {
    private static final int COURSE_FEE = 600;
    private static final String[] COURSES = {
        "History 101", "Mathematics 101", "English 101",
        "Chemistry 101", "Computer Science 101"
    };

    private final String firstName;
    private final String lastName;
    private final int gradeYear;
    private String studentId;
    private int tuitionBalance;

    public Student(String firstName, String lastName, int gradeYear) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.gradeYear = gradeYear;
        this.tuitionBalance = 0;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public int getGradeYear() {
        return gradeYear;
    }

    public String getStudentId() {
        return studentId;
    }

    public int getTuitionBalance() {
        return tuitionBalance;
    }

    public static String[] getCourses() {
        return COURSES.clone();
    }

    public static Student findById(Connection connection, String id) throws SQLException {
        String sql = "SELECT first_name, last_name, grade_year, tuition_balance "
                + "FROM students WHERE student_id = ?";
        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setString(1, id);
            try (ResultSet result = query.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                Student student = new Student(result.getString("first_name"),
                        result.getString("last_name"), result.getInt("grade_year"));
                student.studentId = id;
                student.tuitionBalance = result.getInt("tuition_balance");
                return student;
            }
        }
    }

    private static String yearName(int year) {
        switch (year) {
            case 1: return "Freshman";
            case 2: return "Sophomore";
            case 3: return "Junior";
            case 4: return "Senior";
            default: return "Unknown";
        }
    }

    public void showStatus(Connection connection) throws SQLException {
        System.out.println("\n----------- Student Details -----------");
        System.out.println("Student ID       : " + studentId);
        System.out.println("Name             : " + getFirstName() + " " + getLastName());
        System.out.println("Year             : " + yearName(getGradeYear()));
        System.out.println("\nEnrolled Courses");

        String sql = "SELECT course_name FROM enrollments WHERE student_id = ? ORDER BY id";
        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setString(1, studentId);
            try (ResultSet result = query.executeQuery()) {
                int count = 0;
                while (result.next()) {
                    count++;
                    System.out.println(count + ". " + result.getString("course_name"));
                }
                if (count == 0) {
                    System.out.println("No courses enrolled.");
                }
            }
        }
        System.out.println("\nRemaining Balance: $" + tuitionBalance);
        System.out.println("---------------------------------------");
    }

    public boolean payTuition(Connection connection, int amount) throws SQLException {
        if (amount <= 0) {
            return false;
        }
        // Check the current balance in the same statement that deducts the payment.
        String sql = "UPDATE students SET tuition_balance = tuition_balance - ? "
                + "WHERE student_id = ? AND tuition_balance >= ?";
        try (PreparedStatement update = connection.prepareStatement(sql)) {
            update.setInt(1, amount);
            update.setString(2, studentId);
            update.setInt(3, amount);
            if (update.executeUpdate() != 1) {
                return false;
            }
        }
        // The database may have changed since the student was first loaded.
        Student updated = findById(connection, studentId);
        if (updated == null) {
            throw new SQLException("Student not found after payment.");
        }
        tuitionBalance = updated.getTuitionBalance();
        return true;
    }

    public static void showAllStudents(Connection connection) throws SQLException {
        String sql = "SELECT s.student_id, s.first_name, s.last_name, s.grade_year, "
                + "COUNT(e.id) AS course_count, s.tuition_balance "
                + "FROM students s LEFT JOIN enrollments e ON s.student_id = e.student_id "
                + "GROUP BY s.student_id, s.first_name, s.last_name, s.grade_year, s.tuition_balance "
                + "ORDER BY s.student_id";

        ArrayList<Object[]> rows = new ArrayList<>();
        int nameWidth = 9;
        try (PreparedStatement query = connection.prepareStatement(sql);
             ResultSet result = query.executeQuery()) {
            while (result.next()) {
                String name = result.getString("first_name") + " " + result.getString("last_name");
                nameWidth = Math.max(nameWidth, name.length());
                rows.add(new Object[] {
                    result.getString("student_id"), name, yearName(result.getInt("grade_year")),
                    result.getString("course_count"), "$" + result.getInt("tuition_balance")
                });
            }
        }
        if (rows.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        String format = "%-10s  %-" + nameWidth + "s  %-9s  %7s  %8s%n";
        System.out.printf(format, "Student ID", "Full Name", "Year", "Courses", "Balance");
        for (Object[] row : rows) {
            System.out.printf(format, row);
        }
    }

    public boolean enrollCourse(Connection connection, int choice) throws SQLException {
        if (choice < 1 || choice > COURSES.length) {
            throw new IllegalArgumentException("Invalid course choice.");
        }
        String addCourse = "INSERT INTO enrollments (student_id, course_name) VALUES (?, ?)";
        String addFee = "UPDATE students SET tuition_balance = tuition_balance + ? "
                + "WHERE student_id = ?";

        connection.setAutoCommit(false);
        try (PreparedStatement insert = connection.prepareStatement(addCourse);
             PreparedStatement update = connection.prepareStatement(addFee)) {
            insert.setString(1, studentId);
            insert.setString(2, COURSES[choice - 1]);
            if (insert.executeUpdate() != 1) {
                throw new SQLException("Enrollment was not saved.");
            }

            update.setInt(1, COURSE_FEE);
            update.setString(2, studentId);
            if (update.executeUpdate() != 1) {
                throw new SQLException("Student balance was not updated.");
            }

            // Read the database total so concurrent changes are included.
            Student updated = findById(connection, studentId);
            if (updated == null) {
                throw new SQLException("Student not found.");
            }
            connection.commit();
            tuitionBalance = updated.getTuitionBalance();
        } catch (SQLException error) {
            connection.rollback();
            connection.setAutoCommit(true);
            if (error.getErrorCode() == 1062) {
                return false;
            }
            throw error;
        }
        connection.setAutoCommit(true);
        return true;
    }

    private int nextSequence(Connection connection) throws SQLException {
        String sql = "SELECT MAX(student_id) FROM students WHERE student_id REGEXP ?";
        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setString(1, "^" + gradeYear + "[0-9]{4}$");
            try (ResultSet result = query.executeQuery()) {
                result.next();
                String lastId = result.getString(1);
                if (lastId == null) {
                    return 1001;
                }
                int lastSequence = Integer.parseInt(lastId.substring(1));
                return Math.max(1001, lastSequence + 1);
            }
        }
    }

    public boolean register(Connection connection) throws SQLException {
        String sql = "INSERT INTO students "
                + "(first_name, last_name, grade_year, student_id, tuition_balance) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement insert = connection.prepareStatement(sql)) {
            insert.setString(1, firstName);
            insert.setString(2, lastName);
            insert.setInt(3, gradeYear);
            insert.setInt(5, tuitionBalance);

            for (int attempt = 1; attempt <= 3; attempt++) {
                int sequence = nextSequence(connection);
                if (sequence > 9999) {
                    return false;
                }
                String candidate = String.valueOf(gradeYear) + sequence;
                insert.setString(4, candidate);
                try {
                    insert.executeUpdate();
                    studentId = candidate;
                    return true;
                } catch (SQLException error) {
                    // Another registration may have just taken this ID.
                    if (error.getErrorCode() != 1062 || attempt == 3) {
                        throw error;
                    }
                }
            }
        }
        return false;
    }
}
