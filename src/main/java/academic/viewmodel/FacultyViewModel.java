package academic.viewmodel;

import academic.dao.FacultyDAO;
import academic.model.Faculty;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FacultyViewModel {
    private final FacultyDAO facultyDAO;

    private List<Faculty> faculties = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public FacultyViewModel(FacultyDAO facultyDAO) {
        this.facultyDAO = facultyDAO;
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

    public void addFaculty(
            String facultyCode,
            String facultyName) throws SQLException {
        validate(facultyCode, facultyName);

        Faculty faculty = new Faculty(
            0,
            facultyCode.trim(),
            facultyName.trim()
        );

        facultyDAO.insert(faculty);

        loadFaculties();
    }

    public void updateFaculty(
            int facultyId,
            String facultyCode,
            String facultyName) throws SQLException {
        validate(facultyCode, facultyName);

        int rows = facultyDAO.update(new Faculty(
            facultyId,
            facultyCode.trim(),
            facultyName.trim()
        ));

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Fakultas tidak ditemukan."
            );
        }

        loadFaculties();
    }

    public void deleteFaculty(int facultyId)
            throws SQLException {
        int rows = facultyDAO.delete(facultyId);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Fakultas tidak ditemukan."
            );
        }

        loadFaculties();
    }

    private void validate(String facultyCode, String facultyName) {
        if (facultyCode == null ||
            facultyCode.trim().isEmpty() ||
            facultyName == null ||
            facultyName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Kode dan Nama Fakultas wajib diisi."
            );
        }

        if (facultyCode.trim().length() > 10) {
            throw new IllegalArgumentException(
                "Kode Fakultas maksimal 10 karakter."
            );
        }
    }
}
