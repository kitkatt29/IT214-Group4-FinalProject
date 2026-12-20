import javax.swing.*;

public class StudentsPanel extends BasePanel {
    private final StudentsService service = new StudentsService(new StudentsDAOImpl());
    private final JTextField sid = text("Student ID"), first = text("First Name"), last = text("Last Name");
    private final JComboBox<String> gender = combo("Gender", "Female", "Male");
    private final JTextField birth = text("Birthdate (YYYY-MM-DD)"), address = text("Address"), contact = text("Contact No.");
    private final JComboBox<String> course = combo("Course");

    public StudentsPanel() {
        super("ID", "First", "Last", "Gender", "Birthdate", "Address", "Contact", "Course");
        button("Add", () -> { service.addStudent(read(sid.getText().trim())); done("Student added."); });
        button("Update", () -> {
            String key = needSelection();
            if (confirm("Save changes?")) { service.updateStudent(read(key)); done("Student updated."); }
        });
        button("Delete", () -> {
            String key = needSelection();
            if (confirm("Delete student and their enrollments?")) { service.deleteStudent(key); done("Student deleted."); }
        });
        button("Clear", this::load);
    }

    private Students read(String key) {
        return new Students(key, first.getText().trim(), last.getText().trim(), (String) gender.getSelectedItem(),
                blank(birth), blank(address), blank(contact), id(course));
    }

    private static String blank(JTextField f) {
        return f.getText().trim().isEmpty() ? null : f.getText().trim();
    }

    @Override
    public void load() throws Exception {
        options(course, "SELECT course_id, course_name FROM courses ORDER BY course_id");
        fill("SELECT student_id,first_name,last_name,gender,birthdate,address,contact_number,course_id FROM students ORDER BY last_name");
        for (JTextField f : new JTextField[]{sid, first, last, birth, address, contact}) f.setText("");
        sid.setEditable(true);
    }

    @Override
    protected void onSelect() {
        sid.setText(selected(0));
        sid.setEditable(false);
        first.setText(selected(1));
        last.setText(selected(2));
        gender.setSelectedItem(selected(3));
        birth.setText(selected(4));
        address.setText(selected(5));
        contact.setText(selected(6));
        choose(course, selected(7));
    }
}
