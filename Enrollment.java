
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EnrollmentModule extends JPanel {

    JComboBox<String> studentBox = new JComboBox<>();
    JComboBox<String> courseBox = new JComboBox<>();
    JComboBox<String> semesterBox = new JComboBox<>(
        new String[]{"1st", "2nd", "Summer"}
    );

    JTextField yearField = new JTextField("2026-2027");

    DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Student", "Course", "Year", "Semester", "Status"}, 0
    );

    JTable table = new JTable(model);

    public EnrollmentModule() {

        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));

        form.add(new JLabel("Student:"));
        form.add(studentBox);

        form.add(new JLabel("Course:"));
        form.add(courseBox);

        form.add(new JLabel("School Year:"));
        form.add(yearField);

        form.add(new JLabel("Semester:"));
        form.add(semesterBox);

        JButton enroll = new JButton("Enroll");
        JButton cancel = new JButton("Cancel");
        JButton refresh = new JButton("Refresh");

        JPanel buttons = new JPanel();

        buttons.add(enroll);
        buttons.add(cancel);
        buttons.add(refresh);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        loadStudents();
        loadCourses();
        loadEnrollments();

        enroll.addActionListener(e -> saveEnrollment());
        cancel.addActionListener(e -> cancelEnrollment());
        refresh.addActionListener(e -> loadEnrollments());
    }

    void loadStudents() {

        studentBox.removeAllItems();

        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT * FROM students"
            );

            while (rs.next()) {
                studentBox.addItem(
                    rs.getInt("student_id") + " | " +
                    rs.getString("first_name") + " " +
                    rs.getString("last_name")
                );
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void loadCourses() {

        courseBox.removeAllItems();

        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT * FROM courses"
            );

            while (rs.next()) {
                courseBox.addItem(
                    rs.getInt("course_id") + " | " +
                    rs.getString("course_code")
                );
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    int getID(JComboBox<String> box) {

        if (box.getSelectedItem() == null) {
            return -1;
        }

        return Integer.parseInt(
            box.getSelectedItem().toString().split(" \\| ")[0]
        );
    }

    void saveEnrollment() {

        int studentID = getID(studentBox);
        int courseID = getID(courseBox);

        if (studentID == -1 || courseID == -1 ||
            yearField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Complete all fields!");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO enrollments " +
                "(student_id, course_id, school_year, semester, status) " +
                "VALUES (?, ?, ?, ?, 'Enrolled')";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, studentID);
            ps.setInt(2, courseID);
            ps.setString(3, yearField.getText());
            ps.setString(4, semesterBox.getSelectedItem().toString());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Enrollment Successful!");

            con.close();

            loadEnrollments();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void cancelEnrollment() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an enrollment!");
            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        try {
            Connection con = DBConnection.getConnection();

            String sql = "UPDATE enrollments SET status='Cancelled' " +
                "WHERE enrollment_id=?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Enrollment Cancelled!");

            con.close();

            loadEnrollments();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    void loadEnrollments() {

        model.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT e.enrollment_id, " +
                "CONCAT(s.first_name, ' ', s.last_name) AS student, " +
                "c.course_code, e.school_year, e.semester, e.status " +
                "FROM enrollments e " +
                "JOIN students s ON e.student_id=s.student_id " +
                "JOIN courses c ON e.course_id=c.course_id"
            );

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("enrollment_id"),
                    rs.getString("student"),
                    rs.getString("course_code"),
                    rs.getString("school_year"),
                    rs.getString("semester"),
                    rs.getString("status")
                });
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
