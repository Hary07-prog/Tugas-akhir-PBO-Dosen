package academic.dao;

import academic.db.DatabaseConnection;
import academic.model.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO implements CrudDao<Course> {

    private Course map(ResultSet rs) throws SQLException {
        return new Course(
                rs.getInt("course_id"),
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getInt("credits")
        );
    }

    @Override
    public List<Course> findAll() throws SQLException {
        String sql = "SELECT course_id, course_code, course_name, credits "
                + "FROM courses ORDER BY course_id";

        List<Course> courses = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                courses.add(map(rs));
            }
        }
        return courses;
    }

    @Override
    public int insert(Course course) throws SQLException {
        String sql = "INSERT INTO courses (course_code, course_name, credits) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setInt(3, course.getCredits());
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(Course course) throws SQLException {
        String sql = "UPDATE courses SET course_code = ?, course_name = ?, credits = ? "
                + "WHERE course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setInt(3, course.getCredits());
            ps.setInt(4, course.getCourseId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int courseId) throws SQLException {
        String sql = "DELETE FROM courses WHERE course_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, courseId);
            return ps.executeUpdate();
        }
    }
}
