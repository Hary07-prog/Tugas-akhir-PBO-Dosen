package academic.model;

public class User {
    private final int userId;
    private final String username;
    private final String fullName;
    private final String role;
    private final String passwordHash;

    public User(int userId, String username, String fullName, String role) {
        this(userId, username, fullName, role, null);
    }

    public User(int userId, String username, String fullName,
                String role, String passwordHash) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.passwordHash = passwordHash;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public String getPasswordHash() { return passwordHash; }

    @Override
    public String toString() {
        return username;
    }
}
