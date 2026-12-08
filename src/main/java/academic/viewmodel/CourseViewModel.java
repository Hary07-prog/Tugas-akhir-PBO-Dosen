package academic.viewmodel;

import academic.dao.CourseDAO;
import academic.model.Course;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseViewModel {
    private static final int MIN_CREDITS = 1;
    private static final int MAX_CREDITS = 6;

    private final CourseDAO courseDAO;

    private List<Course> courses = new ArrayList<>();

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

    public CourseViewModel(CourseDAO courseDAO) {
        this.courseDAO = courseDAO;
    }

    public List<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadCourses() throws SQLException {
        courses = courseDAO.findAll();
        changes.firePropertyChange("courses", null, getCourses());
    }

    public void addCourse(String courseCode, String courseName, String creditsText) throws SQLException {
        Course course = buildValidatedCourse(0, courseCode, courseName, creditsText);
        courseDAO.insert(course);
        loadCourses();
    }

    public void updateCourse(int courseId, String courseCode,
                             String courseName, String creditsText) throws SQLException {
        Course course = buildValidatedCourse(courseId, courseCode, courseName, creditsText);
        int rows = courseDAO.update(course);
        if (rows == 0) {
            throw new IllegalArgumentException("Mata kuliah tidak ditemukan.");
        }
        loadCourses();
    }

    public void deleteCourse(int courseId) throws SQLException {
        int rows = courseDAO.delete(courseId);
        if (rows == 0) {
            throw new IllegalArgumentException("Mata kuliah tidak ditemukan.");
        }
        loadCourses();
    }

    private Course buildValidatedCourse(int courseId, String courseCode,
                                        String courseName, String creditsText) {
        if (courseCode == null || courseCode.trim().isEmpty()
                || courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode dan Nama Mata Kuliah wajib diisi.");
        }

        String trimmedCode = courseCode.trim();
        String trimmedName = courseName.trim();

        if (trimmedCode.length() > 10) {
            throw new IllegalArgumentException("Kode Mata Kuliah maksimal 10 karakter.");
        }
        if (trimmedName.length() > 100) {
            throw new IllegalArgumentException("Nama Mata Kuliah maksimal 100 karakter.");
        }

        if (creditsText == null || creditsText.trim().isEmpty()) {
            throw new IllegalArgumentException("SKS wajib diisi.");
        }

        int credits;
        try {
            credits = Integer.parseInt(creditsText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("SKS harus berupa angka.");
        }

        if (credits < MIN_CREDITS || credits > MAX_CREDITS) {
            throw new IllegalArgumentException(
                    "SKS harus antara " + MIN_CREDITS + " sampai " + MAX_CREDITS + ".");
        }

        return new Course(courseId, trimmedCode, trimmedName, credits);
    }
}
