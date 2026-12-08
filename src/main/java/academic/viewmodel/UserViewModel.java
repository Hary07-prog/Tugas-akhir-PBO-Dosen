package academic.viewmodel;

import academic.dao.UserDAO;
import academic.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserViewModel {
    private final UserDAO userDAO;

    private final User currentUser;

    private List<User> users = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public UserViewModel(UserDAO userDAO, User currentUser) {
        this.userDAO = userDAO;
        this.currentUser = currentUser;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public List<User> getUsers() {
        return new ArrayList<>(users);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadUsers() throws SQLException {
        users = userDAO.findAll();

        changes.firePropertyChange(
            "users", null, getUsers()
        );
    }

    public void addUser(
            String username,
            String fullName,
            String role,
            char[] password) throws SQLException {
        validate(username, fullName, role);

        if (password.length < 6) {
            throw new IllegalArgumentException(
                "Password minimal 6 karakter."
            );
        }

        // Password di-hash dulu; yang masuk database hanya hash-nya
        String hash = BCrypt.hashpw(new String(password), BCrypt.gensalt());

        User user = new User(
            0, username.trim(), fullName.trim(), role, hash
        );

        userDAO.insert(user);

        loadUsers();
    }

    // Password dikosongkan = password lama tidak diganti
    public void updateUser(
            int userId,
            String username,
            String fullName,
            String role,
            char[] password) throws SQLException {
        validate(username, fullName, role);

        String hash = null;

        if (password.length > 0) {
            if (password.length < 6) {
                throw new IllegalArgumentException(
                    "Password minimal 6 karakter."
                );
            }
            hash = BCrypt.hashpw(new String(password), BCrypt.gensalt());
        }

        int rows = userDAO.update(new User(
            userId, username.trim(), fullName.trim(), role, hash
        ));

        if (rows == 0) {
            throw new IllegalArgumentException(
                "User tidak ditemukan."
            );
        }

        loadUsers();
    }

    public void deleteUser(int userId) throws SQLException {
        if (userId == currentUser.getUserId()) {
            throw new IllegalArgumentException(
                "Akun yang sedang login tidak boleh dihapus."
            );
        }

        int rows = userDAO.delete(userId);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "User tidak ditemukan."
            );
        }

        loadUsers();
    }

    private void validate(String username, String fullName, String role) {
        if (username == null ||
            username.trim().isEmpty() ||
            fullName == null ||
            fullName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Username dan Nama Lengkap wajib diisi."
            );
        }

        if (username.trim().length() < 3 ||
            username.trim().contains(" ")) {

            throw new IllegalArgumentException(
                "Username minimal 3 karakter dan tidak boleh ada spasi."
            );
        }

        if (role == null) {
            throw new IllegalArgumentException(
                "Role wajib dipilih."
            );
        }
    }
}
