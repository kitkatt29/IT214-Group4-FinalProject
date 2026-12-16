import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/* ===================== MODEL ===================== */
class Students {
    private String studentId;
    private String firstName;
    private String lastName;
    private String gender;
    private LocalDate birthdate;
    private String address;
    private String contactNumber;
    private String courseId;

    public Students() {}

    public Students(String studentId, String firstName, String lastName, String gender,
                    LocalDate birthdate, String address, String contactNumber, String courseId) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.birthdate = birthdate;
        this.address = address;
        this.contactNumber = contactNumber;
        this.courseId = courseId;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getBirthdate() { return birthdate; }
    public void setBirthdate(LocalDate birthdate) { this.birthdate = birthdate; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    @Override
    public String toString() {
        return String.format("%-10s %-15s %-15s %-8s %-12s %-12s %-10s %-25s",
                studentId, firstName, lastName, gender,
                birthdate == null ? "" : birthdate.toString(),
                contactNumber == null ? "" : contactNumber,
                courseId == null ? "" : courseId,
                address == null ? "" : address);
    }
}

/* ===================== DB CONNECTION ===================== */
class StudentDBConnection {
    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/student_enrollment_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

/* ===================== DAO ===================== */
interface StudentsDAO {
    boolean add(Students s) throws SQLException;
    boolean update(Students s) throws SQLException;
    boolean delete(String studentId) throws SQLException;
    Students findById(String studentId) throws SQLException;
    List<Students> findAll() throws SQLException;
    List<Students> findByCourse(String courseId) throws SQLException;
    List<Students> searchByName(String keyword) throws SQLException;
}

class StudentsDAOImpl implements StudentsDAO {

    private Students map(ResultSet rs) throws SQLException {
        Date bd = rs.getDate("birthdate");
        return new Students(
                rs.getString("student_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("gender"),
                bd == null ? null : bd.toLocalDate(),
                rs.getString("address"),
                rs.getString("contact_number"),
                rs.getString("course_id"));
    }

    private void bind(PreparedStatement ps, Students s, boolean forInsert) throws SQLException {
        int i = 1;
        if (forInsert) ps.setString(i++, s.getStudentId());
        ps.setString(i++, s.getFirstName());
        ps.setString(i++, s.getLastName());
        ps.setString(i++, s.getGender());
        if (s.getBirthdate() == null) ps.setNull(i++, Types.DATE);
        else ps.setDate(i++, Date.valueOf(s.getBirthdate()));
        ps.setString(i++, s.getAddress());
        ps.setString(i++, s.getContactNumber());
        ps.setString(i++, s.getCourseId());
        if (!forInsert) ps.setString(i, s.getStudentId());
    }

    @Override
    public boolean add(Students s) throws SQLException {
        String sql = "INSERT INTO students (student_id, first_name, last_name, gender, "
                   + "birthdate, address, contact_number, course_id) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = StudentDBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, s, true);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Students s) throws SQLException {
        String sql = "UPDATE students SET first_name=?, last_name=?, gender=?, birthdate=?, "
                   + "address=?, contact_number=?, course_id=? WHERE student_id=?";
        try (Connection con = StudentDBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, s, false);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(String studentId) throws SQLException {
        // Note: enrollments of this student are removed too (ON DELETE CASCADE).
        String sql = "DELETE FROM students WHERE student_id=?";
        try (Connection con = StudentDBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Students findById(String studentId) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id=?";
        try (Connection con = StudentDBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public List<Students> findAll() throws SQLException {
        List<Students> list = new ArrayList<>();
        try (Connection con = StudentDBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM students ORDER BY last_name, first_name")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public List<Students> findByCourse(String courseId) throws SQLException {
        List<Students> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE course_id=? ORDER BY last_name, first_name";
        try (Connection con = StudentDBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public List<Students> searchByName(String keyword) throws SQLException {
        List<Students> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE first_name LIKE ? OR last_name LIKE ? "
                   + "ORDER BY last_name, first_name";
        try (Connection con = StudentDBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }
}

/* ===================== SERVICE ===================== */
class StudentsService {
    private final StudentsDAO dao;

    // DAO is injected through the constructor
    StudentsService(StudentsDAO dao) {
        this.dao = dao;
    }

    private void validate(Students s) {
        if (s.getStudentId() == null || s.getStudentId().trim().isEmpty())
            throw new IllegalArgumentException("Student ID is required.");
        if (s.getFirstName() == null || s.getFirstName().trim().isEmpty())
            throw new IllegalArgumentException("First name is required.");
        if (s.getLastName() == null || s.getLastName().trim().isEmpty())
            throw new IllegalArgumentException("Last name is required.");
        if (s.getBirthdate() != null && s.getBirthdate().isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Birthdate cannot be in the future.");
    }

    boolean addStudent(Students s) throws SQLException {
        validate(s);
        if (dao.findById(s.getStudentId()) != null)
            throw new IllegalArgumentException("Student ID already exists.");
        return dao.add(s);
    }

    boolean updateStudent(Students s) throws SQLException {
        validate(s);
        return dao.update(s);
    }

    boolean deleteStudent(String id) throws SQLException { return dao.delete(id); }
    Students getStudent(String id) throws SQLException { return dao.findById(id); }
    List<Students> getAllStudents() throws SQLException { return dao.findAll(); }
    List<Students> getStudentsByCourse(String courseId) throws SQLException { return dao.findByCourse(courseId); }
    List<Students> search(String keyword) throws SQLException { return dao.searchByName(keyword); }
}

/* ===================== INJECTOR ===================== */
// Simple manual dependency injector: wires DAO -> Service in one place.
class StudentInjector {
    private static StudentsDAO studentsDAO;
    private static StudentsService studentsService;

    static StudentsDAO getStudentsDAO() {
        if (studentsDAO == null) studentsDAO = new StudentsDAOImpl();
        return studentsDAO;
    }

    static StudentsService getStudentsService() {
        if (studentsService == null) studentsService = new StudentsService(getStudentsDAO());
        return studentsService;
    }
}

/* ===================== MAIN ===================== */
public class StudentApp {

    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        StudentsService service = StudentInjector.getStudentsService();

        while (true) {
            System.out.println("\n=== STUDENTS MENU ===");
            System.out.println("1. Add student");
            System.out.println("2. Update student");
            System.out.println("3. Delete student");
            System.out.println("4. Find by ID");
            System.out.println("5. Search by name");
            System.out.println("6. List all");
            System.out.println("7. List by course");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        System.out.println(service.addStudent(readStudent(null))
                                ? "Student added." : "Add failed.");
                        break;
                    case "2":
                        String uid = ask("Student ID to update");
                        if (service.getStudent(uid) == null) { System.out.println("Not found."); break; }
                        System.out.println(service.updateStudent(readStudent(uid))
                                ? "Student updated." : "Update failed.");
                        break;
                    case "3":
                        System.out.println(service.deleteStudent(ask("Student ID to delete"))
                                ? "Student deleted." : "Not found.");
                        break;
                    case "4":
                        Students s = service.getStudent(ask("Student ID"));
                        System.out.println(s == null ? "Not found." : header() + "\n" + s);
                        break;
                    case "5":
                        printList(service.search(ask("Name keyword")));
                        break;
                    case "6":
                        printList(service.getAllStudents());
                        break;
                    case "7":
                        printList(service.getStudentsByCourse(ask("Course ID")));
                        break;
                    case "0":
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static String ask(String label) {
        System.out.print(label + ": ");
        return in.nextLine().trim();
    }

    private static String blankToNull(String v) {
        return v.isEmpty() ? null : v;
    }

    private static Students readStudent(String fixedId) {
        String id = fixedId != null ? fixedId : ask("Student ID");
        String first = ask("First name");
        String last = ask("Last name");
        String gender = blankToNull(ask("Gender"));
        String bd = ask("Birthdate (YYYY-MM-DD, blank to skip)");
        LocalDate birthdate = bd.isEmpty() ? null : LocalDate.parse(bd);
        String address = blankToNull(ask("Address"));
        String contact = blankToNull(ask("Contact number"));
        String course = blankToNull(ask("Course ID (must exist in courses table)"));
        return new Students(id, first, last, gender, birthdate, address, contact, course);
    }

    private static String header() {
        return String.format("%-10s %-15s %-15s %-8s %-12s %-12s %-10s %-25s",
                "ID", "First", "Last", "Gender", "Birthdate", "Contact", "Course", "Address");
    }

    private static void printList(List<Students> list) {
        if (list.isEmpty()) { System.out.println("No students found."); return; }
        System.out.println(header());
        list.forEach(System.out::println);
    }
}
