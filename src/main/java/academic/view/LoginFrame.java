package academic.view;

import academic.dao.UserDAO;
import academic.model.User;
import academic.viewmodel.LoginViewModel;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class LoginFrame extends javax.swing.JFrame {

    private LoginViewModel viewModel;

    public LoginFrame(LoginViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(loginButton);   
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        usernameLabel = new javax.swing.JLabel();
        passwordLabel = new javax.swing.JLabel();
        usernameField = new javax.swing.JTextField();
        passwordField = new javax.swing.JPasswordField();
        loginButton = new javax.swing.JButton();
        exitButton = new javax.swing.JButton();

        setTitle("SIAKAD - Login");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("SIAKAD - Sistem Informasi Akademik");
        titleLabel.setBounds(20, 15, 320, 25);
        getContentPane().add(titleLabel);

        usernameLabel.setText("Username");
        usernameLabel.setBounds(20, 60, 90, 25);
        getContentPane().add(usernameLabel);
        usernameField.setBounds(115, 60, 200, 28);
        getContentPane().add(usernameField);

        passwordLabel.setText("Password");
        passwordLabel.setBounds(20, 95, 90, 25);
        getContentPane().add(passwordLabel);
        passwordField.setBounds(115, 95, 200, 28);
        getContentPane().add(passwordField);

        loginButton.setText("Login");
        loginButton.addActionListener(this::loginButtonActionPerformed);
        loginButton.setBounds(115, 140, 95, 30);
        getContentPane().add(loginButton);

        exitButton.setText("Keluar");
        exitButton.addActionListener(this::exitButtonActionPerformed);
        exitButton.setBounds(220, 140, 95, 30);
        getContentPane().add(exitButton);

        setSize(365, 235);
        setResizable(false);
    }

    private void loginButtonActionPerformed(java.awt.event.ActionEvent evt) {
        handleLogin();
    }

    private void exitButtonActionPerformed(java.awt.event.ActionEvent evt) {
        System.exit(0);
    }

    private void handleLogin() {
        char[] password = passwordField.getPassword();

        try {
            User user = viewModel.login(
                usernameField.getText(),
                password
            );

            if (user == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Username atau password salah."
                );

                return;
            }

            MainFrame frame = new MainFrame(user);

            frame.setVisible(true);

            dispose();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage()
            );
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                e.getMessage()
            );
        } finally {
            java.util.Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    private javax.swing.JButton exitButton;
    private javax.swing.JButton loginButton;
    private javax.swing.JPasswordField passwordField;
    private javax.swing.JLabel passwordLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JTextField usernameField;
    private javax.swing.JLabel usernameLabel;
}
