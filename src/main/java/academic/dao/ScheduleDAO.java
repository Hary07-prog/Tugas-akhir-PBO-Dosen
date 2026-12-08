package academic.dao;

import academic.db.DatabaseConnection;
import academic.model.AcademicPeriod;
import academic.model.ClassSchedule;
import academic.model.Course;
import academic.model.Lecturer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAO implements CrudDao<ClassSchedule> {

    private ClassSchedule map(ResultSet rs) throws SQLException {
        Course course = new Course(
                rs.getInt("course_id"),
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getInt("credits")
        );

        Lecturer lecturer = new Lecturer(
                rs.getInt("lecturer_id"),
                rs.getString("lecturer_number"),
                rs.getString("lecturer_name"),
                rs.getString("lecturer_email")
        );

        AcademicPeriod period = new AcademicPeriod(
                rs.getInt("period_id"),
                rs.getString("period_name"),
                rs.getInt("is_active") == 1
        );

        return new ClassSchedule(
                rs.getInt("schedule_id"),
                course,
                lecturer,
                period,
                rs.getString("class_name"),
                rs.getString("day_of_week"),
                rs.getTime("start_time").toLocalTime(),
                rs.getTime("end_time").toLocalTime(),
                rs.getString("room"),
                rs.getInt("capacity")
        );
    }

    @Override
    public List<ClassSchedule> findAll() throws SQLException {
        String sql = "SELECT cs.schedule_id, cs.class_name, cs.day_of_week, "
                + "cs.start_time, cs.end_time, cs.room, cs.capacity, "
                + "c.course_id, c.course_code, c.course_name, c.credits, "
                + "l.lecturer_id, l.lecturer_number, l.full_name AS lecturer_name, l.email AS lecturer_email, "
                + "p.period_id, p.period_name, p.is_active "
                + "FROM class_schedules cs "
                + "JOIN courses c ON cs.course_id = c.course_id "
                + "JOIN lecturers l ON cs.lecturer_id = l.lecturer_id "
                + "JOIN academic_periods p ON cs.period_id = p.period_id "
                + "ORDER BY cs.schedule_id";

        List<ClassSchedule> schedules = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                schedules.add(map(rs));
            }
        }
        return schedules;
    }

    @Override
    public int insert(ClassSchedule schedule) throws SQLException {
        String sql = "INSERT INTO class_schedules "
                + "(course_id, lecturer_id, period_id, class_name, day_of_week, "
                + "start_time, end_time, room, capacity) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindParams(ps, schedule);
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(ClassSchedule schedule) throws SQLException {
        String sql = "UPDATE class_schedules SET course_id = ?, lecturer_id = ?, "
                + "period_id = ?, class_name = ?, day_of_week = ?, start_time = ?, "
                + "end_time = ?, room = ?, capacity = ? WHERE schedule_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindParams(ps, schedule);
            ps.setInt(10, schedule.getScheduleId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int scheduleId) throws SQLException {
        String sql = "DELETE FROM class_schedules WHERE schedule_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, scheduleId);
            return ps.executeUpdate();
        }
    }

    private void bindParams(PreparedStatement ps, ClassSchedule schedule) throws SQLException {
        ps.setInt(1, schedule.getCourse().getCourseId());
        ps.setInt(2, schedule.getLecturer().getLecturerId());
        ps.setInt(3, schedule.getPeriod().getPeriodId());
        ps.setString(4, schedule.getClassName());
        ps.setString(5, schedule.getDayOfWeek());
        ps.setTime(6, Time.valueOf(schedule.getStartTime()));
        ps.setTime(7, Time.valueOf(schedule.getEndTime()));
        ps.setString(8, schedule.getRoom());
        ps.setInt(9, schedule.getCapacity());
    }
}
