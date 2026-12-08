package academic.dao;

import academic.db.DatabaseConnection;
import academic.model.Faculty;
import academic.model.StudyProgram;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudyProgramDAO implements CrudDao<StudyProgram> {

    @Override
    public List<StudyProgram> findAll() throws SQLException {
        String sql = "SELECT p.program_id, p.program_code, p.program_name, "
                + "f.faculty_id, f.faculty_code, f.faculty_name "
                + "FROM study_programs p "
                + "JOIN faculties f ON p.faculty_id = f.faculty_id "
                + "ORDER BY p.program_id";

        List<StudyProgram> programs = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Faculty faculty = new Faculty(
                        rs.getInt("faculty_id"),
                        rs.getString("faculty_code"),
                        rs.getString("faculty_name"));

                programs.add(new StudyProgram(
                        rs.getInt("program_id"),
                        rs.getString("program_code"),
                        rs.getString("program_name"),
                        faculty));
            }
        }
        return programs;
    }

    @Override
    public int insert(StudyProgram program) throws SQLException {
        String sql = "INSERT INTO study_programs "
                + "(program_code, program_name, faculty_id) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, program.getProgramCode());
            ps.setString(2, program.getProgramName());
            ps.setInt(3, program.getFaculty().getFacultyId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(StudyProgram program) throws SQLException {
        String sql = "UPDATE study_programs SET program_code = ?, "
                + "program_name = ?, faculty_id = ? WHERE program_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, program.getProgramCode());
            ps.setString(2, program.getProgramName());
            ps.setInt(3, program.getFaculty().getFacultyId());
            ps.setInt(4, program.getProgramId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int programId) throws SQLException {
        String sql = "DELETE FROM study_programs WHERE program_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, programId);
            return ps.executeUpdate();
        }
    }
}
