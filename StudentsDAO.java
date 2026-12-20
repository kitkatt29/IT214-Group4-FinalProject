import java.sql.SQLException;

public interface StudentsDAO {
    void add(Students s) throws SQLException;
    void update(Students s) throws SQLException;
    void delete(String studentId) throws SQLException;
}
