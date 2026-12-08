package academic.dao;

import academic.db.DatabaseConnection;
import academic.model.Lecturer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LecturerDAO implements CrudDao<Lecturer> {

    private Lecturer map(ResultSet rs) throws SQLException {
        return new Lecturer(
                rs.getInt("lecturer_id"),
                rs.getString("lecturer_number"),
                rs.getString("full_name"),
                rs.getString("email")
        );
    }

    @Override
    public List<Lecturer> findAll() throws SQLException {
        String sql = "SELECT lecturer_id, lecturer_number, full_name, email "
                + "FROM lecturers ORDER BY lecturer_id";

        List<Lecturer> lecturers = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lecturers.add(map(rs));
            }
        }
        return lecturers;
    }

    @Override
    public int insert(Lecturer lecturer) throws SQLException {
        String sql = "INSERT INTO lecturers (lecturer_number, full_name, email) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lecturer.getLecturerNumber());
            ps.setString(2, lecturer.getFullName());
            ps.setString(3, lecturer.getEmail());
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(Lecturer lecturer) throws SQLException {
        String sql = "UPDATE lecturers SET lecturer_number = ?, full_name = ?, email = ? "
                + "WHERE lecturer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, lecturer.getLecturerNumber());
            ps.setString(2, lecturer.getFullName());
            ps.setString(3, lecturer.getEmail());
            ps.setInt(4, lecturer.getLecturerId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int lecturerId) throws SQLException {
        String sql = "DELETE FROM lecturers WHERE lecturer_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lecturerId);
            return ps.executeUpdate();
        }
    }
}
