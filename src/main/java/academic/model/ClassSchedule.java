package academic.model;

import java.time.LocalTime;

public class ClassSchedule {
    private final int scheduleId;
    private final Course course;
    private final Lecturer lecturer;
    private final AcademicPeriod period;
    private final String className;
    private final String dayOfWeek;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String room;
    private final int capacity;

    public ClassSchedule(int scheduleId, Course course, Lecturer lecturer,
                         AcademicPeriod period, String className, String dayOfWeek,
                         LocalTime startTime, LocalTime endTime, String room, int capacity) {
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
            throw new IllegalArgumentException("Nama kelas wajib diisi.");
        }
        if (dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            throw new IllegalArgumentException("Hari kuliah wajib dipilih.");
        }
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Jam mulai dan jam selesai wajib diisi.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Jam mulai harus lebih awal dari jam selesai.");
        }
        if (room == null || room.trim().isEmpty()) {
            throw new IllegalArgumentException("Ruang kuliah wajib diisi.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kapasitas kelas harus lebih besar dari 0.");
        }

        this.scheduleId = scheduleId;
        this.course = course;
        this.lecturer = lecturer;
        this.period = period;
        this.className = className.trim();
        this.dayOfWeek = dayOfWeek.trim();
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room.trim();
        this.capacity = capacity;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public Course getCourse() {
        return course;
    }

    public Lecturer getLecturer() {
        return lecturer;
    }

    public AcademicPeriod getPeriod() {
        return period;
    }

    public String getClassName() {
        return className;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getRoom() {
        return room;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return course.getCourseCode() + " - " + course.getCourseName()
                + " - " + className + " - " + period.getPeriodName();
    }
}
