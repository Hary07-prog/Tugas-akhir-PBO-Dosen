package academic.model;

public class Faculty {
    private final int facultyId;
    private final String facultyCode;
    private final String facultyName;

    public Faculty(int facultyId, String facultyCode, String facultyName) {
        this.facultyId = facultyId;
        this.facultyCode = facultyCode;
        this.facultyName = facultyName;
    }

    public int getFacultyId() { return facultyId; }
    public String getFacultyCode() { return facultyCode; }
    public String getFacultyName() { return facultyName; }

    @Override
    public String toString() {
        return facultyCode + " - " + facultyName;
    }
}
