package academic.view;

import academic.dao.UserDAO;
import academic.model.User;
import academic.viewmodel.UserViewModel;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class UserFrame extends javax.swing.JFrame {

    private UserViewModel viewModel;
    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"ID", "Username", "Nama Lengkap", "Role"},
            0
        );

    public UserFrame(User currentUser) {
        this(new UserViewModel(new UserDAO(), currentUser));
    }

    public UserFrame(UserViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);

        userTable.setModel(tableModel);

        viewModel.addPropertyChangeListener(event -> {
            if ("users".equals(event.getPropertyName())) {
                renderUsers();
            }
        });

        try {
            viewModel.loadUsers();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void renderUsers() {
        tableModel.setRowCount(0);

        for (User user : viewModel.getUsers()) {
            tableModel.addRow(new Object[]{
                user.getUserId(),
                user.getUsername(),
                user.getFullName(),
                user.getRole()
            });
        }

        countLabel.setText(
            "Total user: " + viewModel.getUsers().size()
        );
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        usernameLabel = new javax.swing.JLabel();
        fullNameLabel = new javax.swing.JLabel();
        roleLabel = new javax.swing.JLabel();
        passwordLabel = new javax.swing.JLabel();
        hintLabel = new javax.swing.JLabel();
        usernameField = new javax.swing.JTextField();
        fullNameField = new javax.swing.JTextField();
        roleCombo = new javax.swing.JComboBox<>();
        passwordField = new javax.swing.JPasswordField();
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        userTable = new javax.swing.JTable();
        countLabel = new javax.swing.JLabel();

        setTitle("Kelola Akun User");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("Kelola Akun User");
        titleLabel.setBounds(20, 15, 300, 25);
        getContentPane().add(titleLabel);

        usernameLabel.setText("Username");
        usernameLabel.setBounds(20, 55, 120, 25);
        getContentPane().add(usernameLabel);
        usernameField.setBounds(150, 55, 200, 28);
        getContentPane().add(usernameField);

        fullNameLabel.setText("Nama Lengkap");
        fullNameLabel.setBounds(20, 90, 120, 25);
        getContentPane().add(fullNameLabel);
        fullNameField.setBounds(150, 90, 300, 28);
        getContentPane().add(fullNameField);

        roleLabel.setText("Role");
        roleLabel.setBounds(20, 125, 120, 25);
        getContentPane().add(roleLabel);
        roleCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"ADMIN", "STAFF"}));
        roleCombo.setBounds(150, 125, 150, 28);
        getContentPane().add(roleCombo);

        passwordLabel.setText("Password");
        passwordLabel.setBounds(20, 160, 120, 25);
        getContentPane().add(passwordLabel);
        passwordField.setBounds(150, 160, 200, 28);
        getContentPane().add(passwordField);
        hintLabel.setText("min. 6 karakter; saat Update, kosongkan = tidak diganti");
        hintLabel.setBounds(360, 160, 330, 25);
        getContentPane().add(hintLabel);

        addButton.setText("Add");
        addButton.addActionListener(this::addButtonActionPerformed);
        addButton.setBounds(20, 200, 85, 30);
        getContentPane().add(addButton);

        updateButton.setText("Update");
        updateButton.addActionListener(this::updateButtonActionPerformed);
        updateButton.setBounds(115, 200, 85, 30);
        getContentPane().add(updateButton);

        deleteButton.setText("Delete");
        deleteButton.addActionListener(this::deleteButtonActionPerformed);
        deleteButton.setBounds(210, 200, 85, 30);
        getContentPane().add(deleteButton);

        clearButton.setText("Clear");
        clearButton.addActionListener(this::clearButtonActionPerformed);
        clearButton.setBounds(305, 200, 85, 30);
        getContentPane().add(clearButton);

        refreshButton.setText("Refresh");
        refreshButton.addActionListener(this::refreshButtonActionPerformed);
        refreshButton.setBounds(400, 200, 85, 30);
        getContentPane().add(refreshButton);

        userTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(userTable);
        jScrollPane1.setBounds(20, 245, 650, 180);
        getContentPane().add(jScrollPane1);

        countLabel.setText("Total user: 0");
        countLabel.setBounds(20, 435, 300, 25);
        getContentPane().add(countLabel);

        setSize(705, 515);
        setResizable(false);
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        char[] password = passwordField.getPassword();

        try {
            viewModel.addUser(usernameField.getText(), fullNameField.getText(),
                    (String) roleCombo.getSelectedItem(), password);
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Username sudah dipakai.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        } finally {
            Arrays.fill(password, '\0');   // kosongkan password dari memori (seperti 9.txt)
        }
    }

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        User selected = getSelectedUser();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih user dulu.");
            return;
        }

        char[] password = passwordField.getPassword();

        try {
            viewModel.updateUser(selected.getUserId(), usernameField.getText(),
                    fullNameField.getText(),
                    (String) roleCombo.getSelectedItem(), password);
            passwordField.setText("");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Username sudah dipakai.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        User selected = getSelectedUser();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih user dulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus " + selected.getUsername() + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                viewModel.deleteUser(selected.getUserId());
                clearForm();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {
        clearForm();
    }

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            this.viewModel.loadUsers();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void userTableMouseClicked(java.awt.event.MouseEvent evt) {
        int selectedRow = userTable.getSelectedRow();

        if (selectedRow >= 0) {
            int modelRow =
                userTable.convertRowIndexToModel(selectedRow);

            usernameField.setText(tableModel.getValueAt(modelRow, 1).toString());
            fullNameField.setText(tableModel.getValueAt(modelRow, 2).toString());
            roleCombo.setSelectedItem(tableModel.getValueAt(modelRow, 3).toString());
            passwordField.setText("");
        }
    }

    private User getSelectedUser() {
        int viewRow = userTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = userTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (User u : viewModel.getUsers()) {
            if (u.getUserId() == id) return u;
        }
        return null;
    }

    private void clearForm() {
        usernameField.setText("");
        fullNameField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);
        userTable.clearSelection();
    }

    private javax.swing.JButton addButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JLabel countLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JTextField fullNameField;
    private javax.swing.JLabel fullNameLabel;
    private javax.swing.JLabel hintLabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPasswordField passwordField;
    private javax.swing.JLabel passwordLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JComboBox<String> roleCombo;
    private javax.swing.JLabel roleLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateButton;
    private javax.swing.JTable userTable;
    private javax.swing.JTextField usernameField;
    private javax.swing.JLabel usernameLabel;
}
