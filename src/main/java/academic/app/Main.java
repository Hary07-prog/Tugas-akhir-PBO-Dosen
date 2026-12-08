package academic.app;

import academic.dao.UserDAO;
import academic.view.LoginFrame;
import academic.viewmodel.LoginViewModel;

public class Main {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() ->
            new LoginFrame(new LoginViewModel(new UserDAO())).setVisible(true)
        );
    }
}
