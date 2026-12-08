package academic.model;

public class Course {
    private final int courseId;
    private final String courseCode;
    private final String courseName;
    private final int credits;

    public Course(int courseId, String courseCode, String courseName, int credits) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode mata kuliah wajib diisi.");
        }
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama mata kuliah wajib diisi.");
        }
        if (credits < 1 || credits > 6) {
            throw new IllegalArgumentException("SKS harus antara 1 sampai 6.");
        }
        this.courseId = courseId;
        this.courseCode = courseCode.trim();
        this.courseName = courseName.trim();
        this.credits = credits;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCredits() {
        return credits;
    }

    @Override
    public String toString() {
        return courseCode + " - " + courseName + " (" + credits + " SKS)";
    }
}
