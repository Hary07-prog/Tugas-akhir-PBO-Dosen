package academic.dao;

import academic.db.DatabaseConnection;
import academic.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;

public class UserDAO implements CrudDao<User> {

    public User authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name, role "
                + "FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                String hash = rs.getString("password_hash");

                if (!BCrypt.checkpw(new String(password), hash)) {
                    return null;
                }

                return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("role"));
            }
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        String sql = "SELECT user_id, username, full_name, role "
                + "FROM users ORDER BY user_id";

        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("role")));
            }
        }
        return users;
    }

    @Override
    public int insert(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, role) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole());

            return ps.executeUpdate();
        }
    }

    @Override
    public int update(User user) throws SQLException {
        boolean changePassword = user.getPasswordHash() != null;

        String sql = changePassword
                ? "UPDATE users SET username = ?, full_name = ?, role = ?, "
                  + "password_hash = ? WHERE user_id = ?"
                : "UPDATE users SET username = ?, full_name = ?, role = ? "
                  + "WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getRole());

            if (changePassword) {
                ps.setString(4, user.getPasswordHash());
                ps.setInt(5, user.getUserId());
            } else {
                ps.setInt(4, user.getUserId());
            }

            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            return ps.executeUpdate();
        }
    }
}
