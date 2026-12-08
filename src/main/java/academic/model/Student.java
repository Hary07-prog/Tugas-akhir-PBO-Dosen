package academic.model;

public class Student extends Person {
    private final String studentNumber;
    private final int entryYear;
    private final StudyProgram studyProgram;

    public Student(int studentId, String studentNumber, String fullName,
                   int entryYear, StudyProgram studyProgram) {
        super(studentId, fullName);
        if (studentNumber == null || studentNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("NIM wajib diisi.");
        }
        if (entryYear < 1900) {
            throw new IllegalArgumentException("Tahun masuk tidak valid.");
        }
        if (studyProgram == null) {
            throw new IllegalArgumentException("Program Studi wajib dipilih.");
        }
        this.studentNumber = studentNumber.trim();
        this.entryYear = entryYear;
        this.studyProgram = studyProgram;
    }

    public int getStudentId() {
        return getId();
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public int getEntryYear() {
        return entryYear;
    }

    public StudyProgram getStudyProgram() {
        return studyProgram;
    }

    @Override
    public String getIdentityNumber() {
        return studentNumber;
    }

    @Override
    public String toString() {
        return studentNumber + " - " + getFullName();
    }
}
