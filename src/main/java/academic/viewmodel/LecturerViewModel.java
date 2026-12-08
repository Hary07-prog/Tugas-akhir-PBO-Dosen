package academic.viewmodel;

import academic.dao.LecturerDAO;
import academic.model.Lecturer;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LecturerViewModel {
    private final LecturerDAO lecturerDAO;

    private List<Lecturer> lecturers = new ArrayList<>();

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

    public LecturerViewModel(LecturerDAO lecturerDAO) {
        this.lecturerDAO = lecturerDAO;
    }

    public List<Lecturer> getLecturers() {
        return new ArrayList<>(lecturers);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadLecturers() throws SQLException {
        lecturers = lecturerDAO.findAll();
        changes.firePropertyChange("lecturers", null, getLecturers());
    }

    public void addLecturer(String lecturerNumber, String fullName, String email) throws SQLException {
        Lecturer lecturer = buildValidatedLecturer(0, lecturerNumber, fullName, email);
        lecturerDAO.insert(lecturer);
        loadLecturers();
    }

    public void updateLecturer(int lecturerId, String lecturerNumber,
                               String fullName, String email) throws SQLException {
        Lecturer lecturer = buildValidatedLecturer(lecturerId, lecturerNumber, fullName, email);
        int rows = lecturerDAO.update(lecturer);
        if (rows == 0) {
            throw new IllegalArgumentException("Dosen tidak ditemukan.");
        }
        loadLecturers();
    }

    public void deleteLecturer(int lecturerId) throws SQLException {
        int rows = lecturerDAO.delete(lecturerId);
        if (rows == 0) {
            throw new IllegalArgumentException("Dosen tidak ditemukan.");
        }
        loadLecturers();
    }

    private Lecturer buildValidatedLecturer(int lecturerId, String lecturerNumber,
                                            String fullName, String email) {
        if (lecturerNumber == null || lecturerNumber.trim().isEmpty()
                || fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("NIDN/NIK dan Nama Dosen wajib diisi.");
        }

        String trimmedNumber = lecturerNumber.trim();
        String trimmedName = fullName.trim();

        if (trimmedNumber.length() > 20) {
            throw new IllegalArgumentException("NIDN/NIK maksimal 20 karakter.");
        }
        if (trimmedName.length() > 100) {
            throw new IllegalArgumentException("Nama Dosen maksimal 100 karakter.");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email wajib diisi.");
        }

        String trimmedEmail = email.trim();
        if (trimmedEmail.length() > 100) {
            throw new IllegalArgumentException("Email maksimal 100 karakter.");
        }
        if (!isValidEmailFormat(trimmedEmail)) {
            throw new IllegalArgumentException(
                    "Format email tidak valid (contoh: dosen@uksw.edu).");
        }

        return new Lecturer(lecturerId, trimmedNumber, trimmedName, trimmedEmail);
    }

    private boolean isValidEmailFormat(String email) {
        if (email.contains(" ")) {
            return false;
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 0 || atIndex != email.lastIndexOf('@')) {
            return false;
        }
        int dotIndex = email.indexOf('.', atIndex + 1);
        return dotIndex > atIndex + 1 && dotIndex < email.length() - 1;
    }
}
