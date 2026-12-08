package academic.viewmodel;

import academic.dao.CourseDAO;
import academic.dao.LecturerDAO;
import academic.dao.PeriodDAO;
import academic.dao.ScheduleDAO;
import academic.model.AcademicPeriod;
import academic.model.ClassSchedule;
import academic.model.Course;
import academic.model.Lecturer;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

public class ScheduleViewModel {
    public static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final ScheduleDAO scheduleDAO;
    private final CourseDAO courseDAO;
    private final LecturerDAO lecturerDAO;
    private final PeriodDAO periodDAO;

    private List<Course> courses = new ArrayList<>();
    private List<Lecturer> lecturers = new ArrayList<>();
    private List<AcademicPeriod> periods = new ArrayList<>();
    private List<ClassSchedule> schedules = new ArrayList<>();

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

    public ScheduleViewModel(ScheduleDAO scheduleDAO, CourseDAO courseDAO,
                             LecturerDAO lecturerDAO, PeriodDAO periodDAO) {
        this.scheduleDAO = scheduleDAO;
        this.courseDAO = courseDAO;
        this.lecturerDAO = lecturerDAO;
        this.periodDAO = periodDAO;
    }

    public List<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    public List<Lecturer> getLecturers() {
        return new ArrayList<>(lecturers);
    }

    public List<AcademicPeriod> getPeriods() {
        return new ArrayList<>(periods);
    }

    public List<ClassSchedule> getSchedules() {
        return new ArrayList<>(schedules);
    }

    public AcademicPeriod getActivePeriod() {
        for (AcademicPeriod period : periods) {
            if (period.isActive()) {
                return period;
            }
        }
        return null;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadCourses() throws SQLException {
        courses = courseDAO.findAll();
        changes.firePropertyChange("courses", null, getCourses());
    }

    public void loadLecturers() throws SQLException {
        lecturers = lecturerDAO.findAll();
        changes.firePropertyChange("lecturers", null, getLecturers());
    }

    public void loadPeriods() throws SQLException {
        periods = periodDAO.findAll();
        changes.firePropertyChange("periods", null, getPeriods());
    }

    public void loadSchedules() throws SQLException {
        schedules = scheduleDAO.findAll();
        changes.firePropertyChange("schedules", null, getSchedules());
    }

    public void loadAll() throws SQLException {
        loadCourses();
        loadLecturers();
        loadPeriods();
        loadSchedules();
    }

    public void addSchedule(Course course, Lecturer lecturer, AcademicPeriod period,
                            String className, String dayOfWeek, String startTimeText,
                            String endTimeText, String room, String capacityText) throws SQLException {
        ClassSchedule schedule = buildValidatedSchedule(
                0, course, lecturer, period, className, dayOfWeek,
                startTimeText, endTimeText, room, capacityText);
        scheduleDAO.insert(schedule);
        loadSchedules();
    }

    public void updateSchedule(int scheduleId, Course course, Lecturer lecturer, AcademicPeriod period,
                               String className, String dayOfWeek, String startTimeText,
                               String endTimeText, String room, String capacityText) throws SQLException {
        ClassSchedule schedule = buildValidatedSchedule(
                scheduleId, course, lecturer, period, className, dayOfWeek,
                startTimeText, endTimeText, room, capacityText);
        int rows = scheduleDAO.update(schedule);
        if (rows == 0) {
            throw new IllegalArgumentException("Jadwal kuliah tidak ditemukan.");
        }
        loadSchedules();
    }

    public void deleteSchedule(int scheduleId) throws SQLException {
        int rows = scheduleDAO.delete(scheduleId);
        if (rows == 0) {
            throw new IllegalArgumentException("Jadwal kuliah tidak ditemukan.");
        }
        loadSchedules();
    }

    private ClassSchedule buildValidatedSchedule(int scheduleId, Course course, Lecturer lecturer,
                                                 AcademicPeriod period, String className, String dayOfWeek,
                                                 String startTimeText, String endTimeText,
                                                 String room, String capacityText) {
        if (course == null) {
            throw new IllegalArgumentException("Mata kuliah wajib dipilih.");
        }
        if (lecturer == null) {
            throw new IllegalArgumentException("Dosen wajib dipilih.");
        }
        if (period == null) {
            throw new IllegalArgumentException("Periode kuliah wajib dipilih.");
        }
        if (className == null || className.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kelas wajib diisi (contoh: A).");
        }

        String trimmedClass = className.trim();
        if (trimmedClass.length() > 10) {
            throw new IllegalArgumentException("Nama kelas maksimal 10 karakter.");
        }

        if (dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            throw new IllegalArgumentException("Hari kuliah wajib dipilih.");
        }

        if (startTimeText == null || startTimeText.trim().isEmpty()
                || endTimeText == null || endTimeText.trim().isEmpty()) {
            throw new IllegalArgumentException("Jam mulai dan jam selesai wajib diisi (format HH:mm).");
        }

        LocalTime startTime;
        LocalTime endTime;
        try {
            startTime = LocalTime.parse(startTimeText.trim(), TIME_FORMAT);
            endTime = LocalTime.parse(endTimeText.trim(), TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Format jam mulai dan jam selesai harus HH:mm (contoh: 08:00).");
        }

        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Jam mulai harus lebih awal dari jam selesai.");
        }

        if (room == null || room.trim().isEmpty()) {
            throw new IllegalArgumentException("Ruang kuliah wajib diisi.");
        }
        String trimmedRoom = room.trim();
        if (trimmedRoom.length() > 30) {
            throw new IllegalArgumentException("Ruang kuliah maksimal 30 karakter.");
        }

        if (capacityText == null || capacityText.trim().isEmpty()) {
            throw new IllegalArgumentException("Kapasitas kelas wajib diisi.");
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capacityText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas kelas harus berupa angka.");
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException("Kapasitas kelas harus lebih besar dari 0.");
        }

        return new ClassSchedule(
                scheduleId, course, lecturer, period,
                trimmedClass, dayOfWeek.trim(), startTime, endTime,
                trimmedRoom, capacity);
    }
}
