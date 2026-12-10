import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JTextField nameField = new JTextField();
    private final JTextField surnameField = new JTextField();
    private final JTextField departmentField = new JTextField();
    private final JTextField studentNoField = new JTextField();
    private final JTextField emailField = new JTextField();

    private final JTextField courseNameField = new JTextField();
    private final JTextField courseCodeField = new JTextField();
    private final JTextField creditField = new JTextField();

    private final JTextField enrollmentStudentNoField = new JTextField();
    private final JTextField enrollmentCourseCodeField = new JTextField();

    private final DefaultTableModel studentModel = model(
            "ID", "Name", "Surname", "Department", "Student No", "Email");
    private final DefaultTableModel courseModel = model(
            "ID", "Course Name", "Course Code", "Credit");
    private final DefaultTableModel enrollmentModel = model(
            "ID", "Student", "Student No", "Course", "Course Code");

    private final JTable studentTable = new JTable(studentModel);
    private final JTable courseTable = new JTable(courseModel);
    private final JTable enrollmentTable = new JTable(enrollmentModel);

    public StudentFrame() {
        setTitle("Student Course Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", createStudentPanel());
        tabs.addTab("Courses", createCoursePanel());
        tabs.addTab("Enrollments", createEnrollmentPanel());
        add(tabs);

        loadStudents();
        loadCourses();
        loadEnrollments();
        setVisible(true);
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = formPanel(6);
        addField(form, "Name", nameField);
        addField(form, "Surname", surnameField);
        addField(form, "Department", departmentField);
        addField(form, "Student No", studentNoField);
        addField(form, "Email", emailField);

        JButton add = new JButton("Add Student");
        JButton clear = new JButton("Clear");
        form.add(add);
        form.add(clear);

        JPanel actions = new JPanel();
        JButton update = new JButton("Update Student");
        JButton delete = new JButton("Delete Student");
        actions.add(update);
        actions.add(delete);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        add.addActionListener(e -> addStudent());
        update.addActionListener(e -> updateStudent());
        delete.addActionListener(e -> deleteStudent());
        clear.addActionListener(e -> clearStudentFields());
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() >= 0) {
                int row = studentTable.convertRowIndexToModel(studentTable.getSelectedRow());
                nameField.setText(valueAt(studentModel, row, 1));
                surnameField.setText(valueAt(studentModel, row, 2));
                departmentField.setText(valueAt(studentModel, row, 3));
                studentNoField.setText(valueAt(studentModel, row, 4));
                emailField.setText(valueAt(studentModel, row, 5));
            }
        });
        return panel;
    }

    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = formPanel(4);
        addField(form, "Course Name", courseNameField);
        addField(form, "Course Code", courseCodeField);
        addField(form, "Credit (1–30)", creditField);

        JButton add = new JButton("Add Course");
        JButton delete = new JButton("Delete Course");
        form.add(add);
        form.add(delete);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        add.addActionListener(e -> addCourse());
        delete.addActionListener(e -> deleteCourse());
        return panel;
    }

    private JPanel createEnrollmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = formPanel(3);
        addField(form, "Student No", enrollmentStudentNoField);
        addField(form, "Course Code", enrollmentCourseCodeField);

        JButton add = new JButton("Enroll Student");
        JButton delete = new JButton("Remove Enrollment");
        form.add(add);
        form.add(delete);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(enrollmentTable), BorderLayout.CENTER);
        add.addActionListener(e -> addEnrollment());
        delete.addActionListener(e -> deleteEnrollment());
        return panel;
    }

    private static JPanel formPanel(int rows) {
        JPanel panel = new JPanel(new GridLayout(rows, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return panel;
    }

    private static void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label + ":"));
        panel.add(field);
    }

    private static String valueAt(DefaultTableModel model, int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void addStudent() {
        if (!validStudentFields()) return;

        String sql = "INSERT INTO students(name, surname, department, student_no, email) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nameField.getText().trim());
            statement.setString(2, surnameField.getText().trim());
            statement.setString(3, departmentField.getText().trim());
            statement.setString(4, studentNoField.getText().trim());
            statement.setString(5, emailField.getText().trim());
            statement.executeUpdate();
            clearStudentFields();
            loadStudents();
            showMessage("Student added.");
        } catch (SQLException error) {
            showError("Student could not be added. Check for duplicate student number or email.", error);
        }
    }

    private void updateStudent() {
        int row = selectedRow(studentTable);
        if (row < 0) {
            showMessage("Select a student first.");
            return;
        }
        if (!validStudentFields()) return;

        int id = Integer.parseInt(valueAt(studentModel, row, 0));
        String sql = "UPDATE students SET name=?, surname=?, department=?, student_no=?, email=? "
                + "WHERE id=?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nameField.getText().trim());
            statement.setString(2, surnameField.getText().trim());
            statement.setString(3, departmentField.getText().trim());
            statement.setString(4, studentNoField.getText().trim());
            statement.setString(5, emailField.getText().trim());
            statement.setInt(6, id);
            statement.executeUpdate();
            clearStudentFields();
            loadStudents();
            showMessage("Student updated.");
        } catch (SQLException error) {
            showError("Student could not be updated. Check for duplicate student number or email.", error);
        }
    }

    private void deleteStudent() {
        int row = selectedRow(studentTable);
        if (row < 0) {
            showMessage("Select a student first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete this student and their enrollments?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        int id = Integer.parseInt(valueAt(studentModel, row, 0));
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM students WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
            clearStudentFields();
            loadStudents();
            loadEnrollments();
        } catch (SQLException error) {
            showError("Student could not be deleted.", error);
        }
    }

    private void loadStudents() {
        studentModel.setRowCount(0);
        String sql = "SELECT id, name, surname, department, student_no, email "
                + "FROM students ORDER BY id";
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                studentModel.addRow(new Object[]{
                        result.getInt("id"), result.getString("name"),
                        result.getString("surname"), result.getString("department"),
                        result.getString("student_no"), result.getString("email")
                });
            }
        } catch (SQLException error) {
            showError("Could not load students. Run database/schema.sql and check the connection.", error);
        }
    }

    private void addCourse() {
        String name = courseNameField.getText().trim();
        String code = courseCodeField.getText().trim();
        int credit;
        try {
            credit = Integer.parseInt(creditField.getText().trim());
        } catch (NumberFormatException error) {
            showMessage("Credit must be a number from 1 to 30.");
            return;
        }
        if (name.isEmpty() || code.isEmpty() || credit < 1 || credit > 30) {
            showMessage("Enter a course name, code, and credit between 1 and 30.");
            return;
        }

        String sql = "INSERT INTO courses(course_name, course_code, credit) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, code);
            statement.setInt(3, credit);
            statement.executeUpdate();
            courseNameField.setText("");
            courseCodeField.setText("");
            creditField.setText("");
            loadCourses();
            showMessage("Course added.");
        } catch (SQLException error) {
            showError("Course could not be added. Check for a duplicate course code.", error);
        }
    }

    private void loadCourses() {
        courseModel.setRowCount(0);
        String sql = "SELECT id, course_name, course_code, credit FROM courses ORDER BY id";
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                courseModel.addRow(new Object[]{
                        result.getInt("id"), result.getString("course_name"),
                        result.getString("course_code"), result.getInt("credit")
                });
            }
        } catch (SQLException error) {
            showError("Could not load courses. Run database/schema.sql and check the connection.", error);
        }
    }

    private void deleteCourse() {
        int row = selectedRow(courseTable);
        if (row < 0) {
            showMessage("Select a course first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete this course and its enrollments?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        int id = Integer.parseInt(valueAt(courseModel, row, 0));
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM courses WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
            loadCourses();
            loadEnrollments();
        } catch (SQLException error) {
            showError("Course could not be deleted.", error);
        }
    }

    private void addEnrollment() {
        String studentNo = enrollmentStudentNoField.getText().trim();
        String courseCode = enrollmentCourseCodeField.getText().trim();
        if (studentNo.isEmpty() || courseCode.isEmpty()) {
            showMessage("Enter a student number and course code.");
            return;
        }

        String sql = "INSERT INTO enrollments(student_id, course_id) "
                + "SELECT s.id, c.id FROM students s CROSS JOIN courses c "
                + "WHERE s.student_no=? AND c.course_code=?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentNo);
            statement.setString(2, courseCode);
            if (statement.executeUpdate() == 0) {
                showMessage("No student or course matches those values.");
                return;
            }
            enrollmentStudentNoField.setText("");
            enrollmentCourseCodeField.setText("");
            loadEnrollments();
            showMessage("Enrollment added.");
        } catch (SQLException error) {
            showError("Enrollment could not be added. The student may already be enrolled.", error);
        }
    }

    private void loadEnrollments() {
        enrollmentModel.setRowCount(0);
        String sql = "SELECT e.id, CONCAT(s.name, ' ', s.surname) AS student, "
                + "s.student_no, c.course_name, c.course_code "
                + "FROM enrollments e JOIN students s ON s.id=e.student_id "
                + "JOIN courses c ON c.id=e.course_id ORDER BY e.id";
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                enrollmentModel.addRow(new Object[]{
                        result.getInt("id"), result.getString("student"),
                        result.getString("student_no"), result.getString("course_name"),
                        result.getString("course_code")
                });
            }
        } catch (SQLException error) {
            showError("Could not load enrollments. Run database/schema.sql and check the connection.", error);
        }
    }

    private void deleteEnrollment() {
        int row = selectedRow(enrollmentTable);
        if (row < 0) {
            showMessage("Select an enrollment first.");
            return;
        }

        int id = Integer.parseInt(valueAt(enrollmentModel, row, 0));
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM enrollments WHERE id=?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
            loadEnrollments();
        } catch (SQLException error) {
            showError("Enrollment could not be removed.", error);
        }
    }

    private boolean validStudentFields() {
        String name = nameField.getText().trim();
        String surname = surnameField.getText().trim();
        String department = departmentField.getText().trim();
        String studentNo = studentNoField.getText().trim();
        String email = emailField.getText().trim();
        int at = email.indexOf('@');
        if (name.isEmpty() || surname.isEmpty() || department.isEmpty()
                || studentNo.isEmpty() || at <= 0 || at == email.length() - 1
                || !email.substring(at).contains(".")) {
            showMessage("Complete all student fields and enter a valid email.");
            return false;
        }
        return true;
    }

    private static int selectedRow(JTable table) {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }

    private void clearStudentFields() {
        nameField.setText("");
        surnameField.setText("");
        departmentField.setText("");
        studentNoField.setText("");
        emailField.setText("");
        studentTable.clearSelection();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showError(String message, Exception error) {
        String details = error.getMessage();
        showMessage(details == null ? message : message + "\n" + details);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentFrame::new);
    }
}
