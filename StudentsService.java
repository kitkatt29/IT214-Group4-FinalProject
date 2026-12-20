import java.sql.SQLException;
import java.time.LocalDate;

public class StudentsService {
    private final StudentsDAO dao;

    public StudentsService(StudentsDAO dao) { this.dao = dao; }

    private void validate(Students s) {
        if (s.getStudentId().isEmpty() || s.getFirstName().isEmpty() || s.getLastName().isEmpty())
            throw new IllegalArgumentException("Student ID, first name and last name are required.");
        if (s.getBirthdate() != null) {
            try {
                if (LocalDate.parse(s.getBirthdate()).isAfter(LocalDate.now()))
                    throw new IllegalArgumentException("Birthdate cannot be in the future.");
            } catch (java.time.format.DateTimeParseException e) {
                throw new IllegalArgumentException("Birthdate must be YYYY-MM-DD.");
            }
        }
    }

    public void addStudent(Students s) throws SQLException { validate(s); dao.add(s); }
    public void updateStudent(Students s) throws SQLException { validate(s); dao.update(s); }
    public void deleteStudent(String id) throws SQLException { dao.delete(id); }
}
