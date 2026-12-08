package academic.dao;

import academic.db.DatabaseConnection;
import academic.model.Faculty;
import academic.model.Student;
import academic.model.StudyProgram;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO implements CrudDao<Student> {

    private Student map(ResultSet rs) throws SQLException {
        Faculty faculty = new Faculty(
                rs.getInt("faculty_id"),
                rs.getString("faculty_code"),
                rs.getString("faculty_name")
        );

        StudyProgram studyProgram = new StudyProgram(
                rs.getInt("program_id"),
                rs.getString("program_code"),
                rs.getString("program_name"),
                faculty
        );

        return new Student(
                rs.getInt("student_id"),
                rs.getString("student_number"),
                rs.getString("full_name"),
                rs.getInt("entry_year"),
                studyProgram
        );
    }

    @Override
    public List<Student> findAll() throws SQLException {
        String sql = "SELECT s.student_id, s.student_number, s.full_name, s.entry_year, "
                + "p.program_id, p.program_code, p.program_name, "
                + "f.faculty_id, f.faculty_code, f.faculty_name "
                + "FROM students s "
                + "JOIN study_programs p ON s.program_id = p.program_id "
                + "JOIN faculties f ON p.faculty_id = f.faculty_id "
                + "ORDER BY s.student_id";

        List<Student> students = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(map(rs));
            }
        }
        return students;
    }

    @Override
    public int insert(Student student) throws SQLException {
        String sql = "INSERT INTO students (student_number, full_name, entry_year, program_id) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getStudentNumber());
            ps.setString(2, student.getFullName());
            ps.setInt(3, student.getEntryYear());
            ps.setInt(4, student.getStudyProgram().getProgramId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(Student student) throws SQLException {
        String sql = "UPDATE students SET student_number = ?, full_name = ?, "
                + "entry_year = ?, program_id = ? WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getStudentNumber());
            ps.setString(2, student.getFullName());
            ps.setInt(3, student.getEntryYear());
            ps.setInt(4, student.getStudyProgram().getProgramId());
            ps.setInt(5, student.getStudentId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            return ps.executeUpdate();
        }
    }
}
