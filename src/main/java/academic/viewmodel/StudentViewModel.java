package academic.viewmodel;

import academic.dao.StudentDAO;
import academic.dao.StudyProgramDAO;
import academic.model.Student;
import academic.model.StudyProgram;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class StudentViewModel {
    private static final int MIN_ENTRY_YEAR = 2000;

    private final StudentDAO studentDAO;
    private final StudyProgramDAO programDAO;

    private List<Student> students = new ArrayList<>();
    private List<StudyProgram> programs = new ArrayList<>();

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

    public StudentViewModel(StudentDAO studentDAO, StudyProgramDAO programDAO) {
        this.studentDAO = studentDAO;
        this.programDAO = programDAO;
    }

    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public List<StudyProgram> getPrograms() {
        return new ArrayList<>(programs);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadPrograms() throws SQLException {
        programs = programDAO.findAll();
        changes.firePropertyChange("programs", null, getPrograms());
    }

    public void loadStudents() throws SQLException {
        students = studentDAO.findAll();
        changes.firePropertyChange("students", null, getStudents());
    }

    public void addStudent(String studentNumber, String fullName,
                           String entryYearText, StudyProgram studyProgram) throws SQLException {
        Student student = buildValidatedStudent(0, studentNumber, fullName, entryYearText, studyProgram);
        studentDAO.insert(student);
        loadStudents();
    }

    public void updateStudent(int studentId, String studentNumber, String fullName,
                              String entryYearText, StudyProgram studyProgram) throws SQLException {
        Student student = buildValidatedStudent(studentId, studentNumber, fullName, entryYearText, studyProgram);
        int rows = studentDAO.update(student);
        if (rows == 0) {
            throw new IllegalArgumentException("Mahasiswa tidak ditemukan.");
        }
        loadStudents();
    }

    public void deleteStudent(int studentId) throws SQLException {
        int rows = studentDAO.delete(studentId);
        if (rows == 0) {
            throw new IllegalArgumentException("Mahasiswa tidak ditemukan.");
        }
        loadStudents();
    }

    private Student buildValidatedStudent(int studentId, String studentNumber, String fullName,
                                          String entryYearText, StudyProgram studyProgram) {
        if (studentNumber == null || studentNumber.trim().isEmpty()
                || fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("NIM dan Nama Lengkap wajib diisi.");
        }

        String trimmedNim = studentNumber.trim();
        String trimmedName = fullName.trim();

        if (trimmedNim.length() > 20) {
            throw new IllegalArgumentException("NIM maksimal 20 karakter.");
        }
        if (trimmedName.length() > 100) {
            throw new IllegalArgumentException("Nama Lengkap maksimal 100 karakter.");
        }

        if (entryYearText == null || entryYearText.trim().isEmpty()) {
            throw new IllegalArgumentException("Tahun Masuk wajib diisi.");
        }

        String trimmedYear = entryYearText.trim();
        if (trimmedYear.length() != 4) {
            throw new IllegalArgumentException("Tahun Masuk harus 4 digit angka.");
        }

        int entryYear;
        try {
            entryYear = Integer.parseInt(trimmedYear);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Tahun Masuk harus berupa 4 digit angka.");
        }

        int maxYear = Year.now().getValue();
        if (entryYear < MIN_ENTRY_YEAR || entryYear > maxYear) {
            throw new IllegalArgumentException(
                    "Tahun Masuk harus antara " + MIN_ENTRY_YEAR + " sampai " + maxYear + ".");
        }

        if (studyProgram == null) {
            throw new IllegalArgumentException("Program Studi wajib dipilih.");
        }

        return new Student(studentId, trimmedNim, trimmedName, entryYear, studyProgram);
    }
}
