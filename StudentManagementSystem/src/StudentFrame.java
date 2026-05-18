import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    JTextField txtName, txtSurname, txtDepartment, txtStudentNo, txtEmail;
    JTextField txtCourseName, txtCourseCode, txtCredit;
    JTextField txtEnrollmentStudentName, txtEnrollmentCourseName;

    JTable studentTable, courseTable, enrollmentTable;

    DefaultTableModel studentModel, courseModel, enrollmentModel;

    public StudentFrame() {
        setTitle("Student Course Management System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.add("Students", createStudentPanel());
        tabbedPane.add("Courses", createCoursePanel());
        tabbedPane.add("Enrollments", createEnrollmentPanel());

        add(tabbedPane);

        loadStudents();
        loadCourses();
        loadEnrollments();

        setVisible(true);
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));

        txtName = new JTextField();
        txtSurname = new JTextField();
        txtDepartment = new JTextField();
        txtStudentNo = new JTextField();
        txtEmail = new JTextField();

        JButton btnAdd = new JButton("Add Student");
        JButton btnUpdate = new JButton("Update Student");
        JButton btnDelete = new JButton("Delete Student");
        JButton btnClear = new JButton("Clear");

        formPanel.add(new JLabel("Name:"));
        formPanel.add(txtName);

        formPanel.add(new JLabel("Surname:"));
        formPanel.add(txtSurname);

        formPanel.add(new JLabel("Department:"));
        formPanel.add(txtDepartment);

        formPanel.add(new JLabel("Student No:"));
        formPanel.add(txtStudentNo);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);

        formPanel.add(btnAdd);
        formPanel.add(btnClear);

        studentModel = new DefaultTableModel();
        studentModel.setColumnIdentifiers(new String[]{"ID", "Name", "Surname", "Department", "Student No", "Email"});
        studentTable = new JTable(studentModel);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnClear.addActionListener(e -> clearStudentFields());

        studentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = studentTable.getSelectedRow();

                txtName.setText(studentModel.getValueAt(row, 1).toString());
                txtSurname.setText(studentModel.getValueAt(row, 2).toString());
                txtDepartment.setText(studentModel.getValueAt(row, 3).toString());
                txtStudentNo.setText(studentModel.getValueAt(row, 4).toString());
                txtEmail.setText(studentModel.getValueAt(row, 5).toString());
            }
        });

        return panel;
    }

    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        txtCourseName = new JTextField();
        txtCourseCode = new JTextField();
        txtCredit = new JTextField();

        JButton btnAddCourse = new JButton("Add Course");
        JButton btnDeleteCourse = new JButton("Delete Course");

        formPanel.add(new JLabel("Course Name:"));
        formPanel.add(txtCourseName);

        formPanel.add(new JLabel("Course Code:"));
        formPanel.add(txtCourseCode);

        formPanel.add(new JLabel("Credit:"));
        formPanel.add(txtCredit);

        formPanel.add(btnAddCourse);
        formPanel.add(btnDeleteCourse);

        courseModel = new DefaultTableModel();
        courseModel.setColumnIdentifiers(new String[]{"ID", "Course Name", "Course Code", "Credit"});
        courseTable = new JTable(courseModel);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);

        btnAddCourse.addActionListener(e -> addCourse());
        btnDeleteCourse.addActionListener(e -> deleteCourse());

        return panel;
    }

    private JPanel createEnrollmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        txtEnrollmentStudentName = new JTextField();
        txtEnrollmentCourseName = new JTextField();

        JButton btnAddEnrollment = new JButton("Add Enrollment");
        JButton btnDeleteEnrollment = new JButton("Delete Enrollment");

        formPanel.add(new JLabel("Student Name:"));
        formPanel.add(txtEnrollmentStudentName);

        formPanel.add(new JLabel("Course Name:"));
        formPanel.add(txtEnrollmentCourseName);

        formPanel.add(btnAddEnrollment);
        formPanel.add(btnDeleteEnrollment);

        enrollmentModel = new DefaultTableModel();
        enrollmentModel.setColumnIdentifiers(new String[]{"ID", "Student Name", "Course Name"});
        enrollmentTable = new JTable(enrollmentModel);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(enrollmentTable), BorderLayout.CENTER);

        btnAddEnrollment.addActionListener(e -> addEnrollment());
        btnDeleteEnrollment.addActionListener(e -> deleteEnrollment());

        return panel;
    }

    public void addStudent() {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO students(name, surname, department, student_no, email) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, txtName.getText());
            pst.setString(2, txtSurname.getText());
            pst.setString(3, txtDepartment.getText());
            pst.setString(4, txtStudentNo.getText());
            pst.setString(5, txtEmail.getText());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student added successfully.");
            clearStudentFields();
            loadStudents();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadStudents() {
        studentModel.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM students";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                studentModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("surname"),
                        rs.getString("department"),
                        rs.getString("student_no"),
                        rs.getString("email")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateStudent() {
        int row = studentTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student.");
            return;
        }

        int id = Integer.parseInt(studentModel.getValueAt(row, 0).toString());

        try {
            Connection con = DBConnection.getConnection();

            String sql = "UPDATE students SET name=?, surname=?, department=?, student_no=?, email=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, txtName.getText());
            pst.setString(2, txtSurname.getText());
            pst.setString(3, txtDepartment.getText());
            pst.setString(4, txtStudentNo.getText());
            pst.setString(5, txtEmail.getText());
            pst.setInt(6, id);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student updated successfully.");
            clearStudentFields();
            loadStudents();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteStudent() {
        int row = studentTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student.");
            return;
        }

        int id = Integer.parseInt(studentModel.getValueAt(row, 0).toString());

        try {
            Connection con = DBConnection.getConnection();

            String sql = "DELETE FROM students WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student deleted successfully.");
            clearStudentFields();
            loadStudents();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addCourse() {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO courses(course_name, course_code, credit) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, txtCourseName.getText());
            pst.setString(2, txtCourseCode.getText());
            pst.setInt(3, Integer.parseInt(txtCredit.getText()));

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Course added successfully.");
            txtCourseName.setText("");
            txtCourseCode.setText("");
            txtCredit.setText("");
            loadCourses();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadCourses() {
        courseModel.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM courses";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                courseModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("course_name"),
                        rs.getString("course_code"),
                        rs.getInt("credit")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteCourse() {
        int row = courseTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course.");
            return;
        }

        int id = Integer.parseInt(courseModel.getValueAt(row, 0).toString());

        try {
            Connection con = DBConnection.getConnection();

            String sql = "DELETE FROM courses WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Course deleted successfully.");
            loadCourses();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addEnrollment() {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO enrollments(student_name, course_name) VALUES (?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setString(1, txtEnrollmentStudentName.getText());
            pst.setString(2, txtEnrollmentCourseName.getText());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Enrollment added successfully.");
            txtEnrollmentStudentName.setText("");
            txtEnrollmentCourseName.setText("");
            loadEnrollments();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadEnrollments() {
        enrollmentModel.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM enrollments";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                enrollmentModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("student_name"),
                        rs.getString("course_name")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteEnrollment() {
        int row = enrollmentTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an enrollment.");
            return;
        }

        int id = Integer.parseInt(enrollmentModel.getValueAt(row, 0).toString());

        try {
            Connection con = DBConnection.getConnection();

            String sql = "DELETE FROM enrollments WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);

            pst.setInt(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Enrollment deleted successfully.");
            loadEnrollments();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void clearStudentFields() {
        txtName.setText("");
        txtSurname.setText("");
        txtDepartment.setText("");
        txtStudentNo.setText("");
        txtEmail.setText("");
    }

    public static void main(String[] args) {
        new StudentFrame();
    }
}