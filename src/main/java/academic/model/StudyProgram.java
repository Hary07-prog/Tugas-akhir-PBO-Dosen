package academic.model;

public class StudyProgram {
    private final int programId;
    private final String programCode;
    private final String programName;

    private final Faculty faculty;

    public StudyProgram(int programId, String programCode,
                        String programName, Faculty faculty) {
        this.programId = programId;
        this.programCode = programCode;
        this.programName = programName;
        this.faculty = faculty;
    }

    public int getProgramId() { return programId; }
    public String getProgramCode() { return programCode; }
    public String getProgramName() { return programName; }
    public Faculty getFaculty() { return faculty; }

    @Override
    public String toString() {
        return programCode + " - " + programName;
    }
}
