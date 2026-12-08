package academic.model;

public class Lecturer extends Person {
    private final String lecturerNumber;
    private final String email;

    public Lecturer(int lecturerId, String lecturerNumber,
                    String fullName, String email) {
        super(lecturerId, fullName);
        if (lecturerNumber == null || lecturerNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("NIDN/NIK wajib diisi.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email wajib diisi.");
        }
        this.lecturerNumber = lecturerNumber.trim();
        this.email = email.trim();
    }

    public int getLecturerId() {
        return getId();
    }

    public String getLecturerNumber() {
        return lecturerNumber;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getIdentityNumber() {
        return lecturerNumber;
    }

    @Override
    public String toString() {
        return lecturerNumber + " - " + getFullName();
    }
}
