import java.sql.SQLException;

public class StudentsDAOImpl implements StudentsDAO {
    @Override
    public void add(Students s) throws SQLException {
        DBConnection.update("INSERT INTO students (student_id,first_name,last_name,gender,birthdate,address,contact_number,course_id) VALUES (?,?,?,?,?,?,?,?)",
                s.getStudentId(), s.getFirstName(), s.getLastName(), s.getGender(), s.getBirthdate(), s.getAddress(), s.getContactNumber(), s.getCourseId());
    }

    @Override
    public void update(Students s) throws SQLException {
        DBConnection.update("UPDATE students SET first_name=?,last_name=?,gender=?,birthdate=?,address=?,contact_number=?,course_id=? WHERE student_id=?",
                s.getFirstName(), s.getLastName(), s.getGender(), s.getBirthdate(), s.getAddress(), s.getContactNumber(), s.getCourseId(), s.getStudentId());
    }

    @Override
    public void delete(String studentId) throws SQLException {
        DBConnection.update("DELETE FROM students WHERE student_id=?", studentId);
    }
}
