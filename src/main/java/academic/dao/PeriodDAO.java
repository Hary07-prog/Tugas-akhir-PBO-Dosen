package academic.dao;

import academic.db.DatabaseConnection;
import academic.model.AcademicPeriod;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PeriodDAO implements CrudDao<AcademicPeriod> {

    private AcademicPeriod map(ResultSet rs) throws SQLException {
        return new AcademicPeriod(
                rs.getInt("period_id"),
                rs.getString("period_name"),
                rs.getInt("is_active") == 1);
    }

    @Override
    public List<AcademicPeriod> findAll() throws SQLException {
        String sql = "SELECT period_id, period_name, is_active "
                + "FROM academic_periods ORDER BY period_id";

        List<AcademicPeriod> periods = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                periods.add(map(rs));
            }
        }
        return periods;
    }

    public AcademicPeriod findActive() throws SQLException {
        String sql = "SELECT period_id, period_name, is_active "
                + "FROM academic_periods WHERE is_active = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? map(rs) : null;
        }
    }

    @Override
    public int insert(AcademicPeriod period) throws SQLException {
        String sql = "INSERT INTO academic_periods (period_name, is_active) VALUES (?, 0)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, period.getPeriodName());
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(AcademicPeriod period) throws SQLException {
        String sql = "UPDATE academic_periods SET period_name = ? WHERE period_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, period.getPeriodName());
            ps.setInt(2, period.getPeriodId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int periodId) throws SQLException {
        String sql = "DELETE FROM academic_periods WHERE period_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, periodId);
            return ps.executeUpdate();
        }
    }

    public void setActive(int periodId) throws SQLException {
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement off = conn.prepareStatement(
                         "UPDATE academic_periods SET is_active = 0");
                 PreparedStatement on = conn.prepareStatement(
                         "UPDATE academic_periods SET is_active = 1 WHERE period_id = ?");
                 PreparedStatement check = conn.prepareStatement(
                         "SELECT COUNT(*) FROM academic_periods WHERE is_active = 1")) {

                off.executeUpdate();

                on.setInt(1, periodId);
                if (on.executeUpdate() == 0) {
                    throw new SQLException("Periode dengan ID " + periodId + " tidak ditemukan.");
                }

                try (ResultSet rs = check.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) != 1) {
                        throw new SQLException("Jumlah periode aktif harus tepat 1.");
                    }
                }

                conn.commit();
            }

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e; 
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
