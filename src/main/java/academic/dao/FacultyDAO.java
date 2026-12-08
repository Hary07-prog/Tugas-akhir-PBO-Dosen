package academic.dao;

import academic.db.DatabaseConnection;
import academic.model.Faculty;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FacultyDAO implements CrudDao<Faculty> {

    @Override
    public List<Faculty> findAll() throws SQLException {
        String sql = "SELECT faculty_id, faculty_code, faculty_name "
                + "FROM faculties ORDER BY faculty_id";

        List<Faculty> faculties = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                faculties.add(new Faculty(
                        rs.getInt("faculty_id"),
                        rs.getString("faculty_code"),
                        rs.getString("faculty_name")));
            }
        }
        return faculties;
    }

    @Override
    public int insert(Faculty faculty) throws SQLException {
        String sql = "INSERT INTO faculties (faculty_code, faculty_name) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, faculty.getFacultyCode());
            ps.setString(2, faculty.getFacultyName());
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(Faculty faculty) throws SQLException {
        String sql = "UPDATE faculties SET faculty_code = ?, faculty_name = ? "
                + "WHERE faculty_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, faculty.getFacultyCode());
            ps.setString(2, faculty.getFacultyName());
            ps.setInt(3, faculty.getFacultyId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int facultyId) throws SQLException {
        String sql = "DELETE FROM faculties WHERE faculty_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, facultyId);
            return ps.executeUpdate();
        }
    }
}
