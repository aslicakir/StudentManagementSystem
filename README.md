# Student Course Management System

A Java Swing desktop application for managing students, courses, and course enrollments with MySQL.

## Features

- Add, update, list, and delete student records
- Add, list, and delete courses
- Enroll a student by student number and course code
- Prevent duplicate student numbers, email addresses, course codes, and enrollments
- Keep enrollment relationships with foreign keys

## Requirements

- JDK 17 or later
- MySQL 8 or later
- MySQL Connector/J added to the project's classpath

## Database setup

1. Open MySQL Workbench or another MySQL client.
2. Run `database/schema.sql` to create the `school_db` database and tables.
3. Set the connection values for the application:
   - `DB_URL`: defaults to `jdbc:mysql://localhost:3306/school_db?useSSL=false&serverTimezone=UTC`
   - `DB_USER`: defaults to `root`
   - `DB_PASSWORD`: defaults to an empty value

For Eclipse, open **Run Configurations → Environment** and add these variables. Avoid saving real database passwords in source files.

## Run in Eclipse

1. Import `StudentManagementSystem` as an existing Java project.
2. Add the MySQL Connector/J JAR to the project's build path.
3. Confirm MySQL is running and the database setup is complete.
4. Run `StudentFrame.java` from `StudentManagementSystem/src`.

To create an enrollment, enter an existing **Student No** and **Course Code**. Deleting a student or course also removes its enrollments.
