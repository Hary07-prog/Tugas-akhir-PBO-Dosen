package academic.viewmodel;

import academic.dao.FacultyDAO;
import academic.dao.StudyProgramDAO;
import academic.model.Faculty;
import academic.model.StudyProgram;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudyProgramViewModel {
    private final StudyProgramDAO programDAO;
    private final FacultyDAO facultyDAO;   // untuk mengisi ComboBox fakultas

    private List<StudyProgram> programs = new ArrayList<>();
    private List<Faculty> faculties = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public StudyProgramViewModel(
            StudyProgramDAO programDAO,
            FacultyDAO facultyDAO) {

        this.programDAO = programDAO;
        this.facultyDAO = facultyDAO;
    }

    public List<StudyProgram> getPrograms() {
        return new ArrayList<>(programs);
    }

    public List<Faculty> getFaculties() {
        return new ArrayList<>(faculties);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadFaculties() throws SQLException {
        faculties = facultyDAO.findAll();

        changes.firePropertyChange(
            "faculties", null, getFaculties()
        );
    }

    public void loadPrograms() throws SQLException {
        programs = programDAO.findAll();

        changes.firePropertyChange(
            "programs", null, getPrograms()
        );
    }

    public void addProgram(
            String programCode,
            String programName,
            Faculty faculty) throws SQLException {
        validate(programCode, programName, faculty);

        StudyProgram program = new StudyProgram(
            0,
            programCode.trim(),
            programName.trim(),
            faculty
        );

        programDAO.insert(program);

        loadPrograms();
    }

    public void updateProgram(
            int programId,
            String programCode,
            String programName,
            Faculty faculty) throws SQLException {
        validate(programCode, programName, faculty);

        int rows = programDAO.update(new StudyProgram(
            programId,
            programCode.trim(),
            programName.trim(),
            faculty
        ));

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Program studi tidak ditemukan."
            );
        }

        loadPrograms();
    }

    public void deleteProgram(int programId)
            throws SQLException {
        int rows = programDAO.delete(programId);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Program studi tidak ditemukan."
            );
        }

        loadPrograms();
    }

    private void validate(
            String programCode,
            String programName,
            Faculty faculty) {

        if (programCode == null ||
            programCode.trim().isEmpty() ||
            programName == null ||
            programName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Kode dan Nama Program Studi wajib diisi."
            );
        }

        if (faculty == null) {
            throw new IllegalArgumentException(
                "Fakultas wajib dipilih."
            );
        }

        if (programCode.trim().length() > 10) {
            throw new IllegalArgumentException(
                "Kode Program Studi maksimal 10 karakter."
            );
        }
    }
}
