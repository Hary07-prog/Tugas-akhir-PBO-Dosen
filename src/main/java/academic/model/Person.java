package academic.model;

public abstract class Person {
    private final int id;
    private final String fullName;

    public Person(int id, String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        this.id = id;
        this.fullName = fullName.trim();
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public abstract String getIdentityNumber();

    @Override
    public String toString() {
        return getIdentityNumber() + " - " + fullName;
    }
}
