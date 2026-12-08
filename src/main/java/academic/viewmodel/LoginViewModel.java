package academic.viewmodel;

import academic.dao.UserDAO;
import academic.model.User;
import java.sql.SQLException;

public class LoginViewModel {
    private final UserDAO userDAO;

    public LoginViewModel(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String username, char[] password) throws SQLException {
        if (username == null ||
            username.trim().isEmpty() ||
            password.length == 0) {

            throw new IllegalArgumentException(
                "Username dan password wajib diisi."
            );
        }

        return userDAO.authenticate(
            username.trim(), password
        );
    }
}
