# Student Database Management System using JDBC

## 1. Project Description

This console application stores student details, course enrollments and outstanding tuition balances in MySQL.

## 2. Objectives

Use Java classes to represent students, run parameterized SQL through JDBC and keep enrollments and tuition charges consistent.

## 3. Technologies Used

Java 17, JDBC, MySQL (InnoDB) and MySQL Connector/J.

## 4. Features

- Register students with unique five-digit IDs. The first digit indicates the grade year.
- Enroll in up to five courses at $600 each. Duplicate enrollments are rejected.
- View student details and balances, make partial or full payments in whole dollars and list all students.

## 5. Project Structure

| File | Purpose |
|---|---|
| `src/StudentDatabaseApp.java` | Console input and main menu |
| `src/Student.java` | Student data and JDBC operations |
| `src/DBConnection.java` | Connection settings and MySQL connection |
| `database.sql` | Database and table definitions |
| `db.properties.example` | Blank local configuration template |
| `README.md` | Setup and usage instructions |

## 6. Database Structure

The `studentdb` database contains two tables. Each has an auto-increment primary key named `id`.

- `students` stores first name, last name, grade year, unique student ID and tuition balance.
- `enrollments` links each course to `students.student_id` through a foreign key. Each student and course pair must be unique.

## 7. Prerequisites

Install JDK 17, [MySQL Community Server](https://dev.mysql.com/downloads/mysql/) and the MySQL command-line client. Start the MySQL service. Check that `java`, `javac` and `mysql` are on PATH.

Clone the repository or extract the ZIP to a private local folder outside cloud storage. Open PowerShell in the folder containing `database.sql`.

## 8. MySQL Setup

Sign in with a local setup account that can create databases and tables.

```powershell
mysql -u root -p
```

Enter the password at the prompt. At the MySQL prompt, run the following commands.

```sql
SOURCE database.sql;
USE studentdb;
SHOW TABLES;
EXIT;
```

Confirm that both tables appear. The application account needs SELECT, INSERT and UPDATE on `studentdb.students` and SELECT and INSERT on `studentdb.enrollments`.

## 9. JDBC Configuration

Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) from MySQL. Choose **Platform Independent** and download the ZIP archive. Extract it and copy the driver JAR into `lib` after running these commands in PowerShell.

```powershell
New-Item -ItemType Directory -Force -Path lib
Copy-Item db.properties.example db.properties
```

Create the copy once. Open `db.properties` in a text editor and save it as UTF-8. Set `db.user` and `db.password` to your local MySQL login. Keep `db.url=jdbc:mysql://localhost:3306/studentdb` unless your host or port differs. Write a literal backslash as `\\` in this file.

Keep `db.properties` private. Do not submit it. Without this file, the application reads `DB_USER`, `DB_PASSWORD` and optionally `DB_URL` from the environment.

## 10. Compilation and Execution

Run both commands from the project folder.

```powershell
javac --release 17 -cp "lib/*" -d out src/DBConnection.java src/Student.java src/StudentDatabaseApp.java
java -cp "out;lib/*" StudentDatabaseApp
```

Enter 0 new students to open the main menu directly. Choose 6 to exit.

## 11. Sample Input and Output

On a fresh database, enter the following values one per line to register a Junior, enroll in two courses, pay $500, view the student and exit.

```text
1
Mira
Shah
3
5
2
0
3
31001
500
1
31001
6
```

Student status from this run

```text
----------- Student Details -----------
Student ID       : 31001
Name             : Mira Shah
Year             : Junior

Enrolled Courses
1. Computer Science 101
2. Mathematics 101

Remaining Balance: $700
---------------------------------------
```

## 12. Screenshots

No screenshots are included. Section 11 shows the console output.

## 13. Author

**Sanjana Kumari**

B.Tech Computer Science Engineering (Cyber Security)
