package academic.view;

import academic.dao.LecturerDAO;
import academic.model.Lecturer;
import academic.model.User;
import academic.viewmodel.LecturerViewModel;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class LecturerFrame extends javax.swing.JFrame {

    private final LecturerViewModel viewModel;
    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"ID", "NIDN/NIK", "Nama Lengkap", "Email"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    public LecturerFrame(User currentUser) {
        this(new LecturerViewModel(new LecturerDAO()));
    }

    public LecturerFrame(LecturerViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);

        lecturerTable.setModel(tableModel);

        viewModel.addPropertyChangeListener(event -> {
            if ("lecturers".equals(event.getPropertyName())) {
                renderLecturers();
            }
        });

        try {
            viewModel.loadLecturers();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void renderLecturers() {
        tableModel.setRowCount(0);

        for (Lecturer lecturer : viewModel.getLecturers()) {
            tableModel.addRow(new Object[]{
                lecturer.getLecturerId(),
                lecturer.getLecturerNumber(),
                lecturer.getFullName(),
                lecturer.getEmail()
            });
        }

        countLabel.setText("Total dosen: " + viewModel.getLecturers().size());
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        nidnLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        emailLabel = new javax.swing.JLabel();
        nidnField = new javax.swing.JTextField();
        nameField = new javax.swing.JTextField();
        emailField = new javax.swing.JTextField();
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        lecturerTable = new javax.swing.JTable();
        countLabel = new javax.swing.JLabel();

        setTitle("Data Dosen");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("Data Dosen");
        titleLabel.setBounds(20, 15, 300, 25);
        getContentPane().add(titleLabel);

        nidnLabel.setText("NIDN / NIK");
        nidnLabel.setBounds(20, 55, 120, 25);
        getContentPane().add(nidnLabel);
        nidnField.setBounds(150, 55, 200, 28);
        getContentPane().add(nidnField);

        nameLabel.setText("Nama Lengkap");
        nameLabel.setBounds(20, 90, 120, 25);
        getContentPane().add(nameLabel);
        nameField.setBounds(150, 90, 320, 28);
        getContentPane().add(nameField);

        emailLabel.setText("Email");
        emailLabel.setBounds(20, 125, 120, 25);
        getContentPane().add(emailLabel);
        emailField.setBounds(150, 125, 320, 28);
        getContentPane().add(emailField);

        addButton.setText("Add");
        addButton.addActionListener(this::addButtonActionPerformed);
        addButton.setBounds(20, 165, 85, 30);
        getContentPane().add(addButton);

        updateButton.setText("Update");
        updateButton.addActionListener(this::updateButtonActionPerformed);
        updateButton.setBounds(115, 165, 85, 30);
        getContentPane().add(updateButton);

        deleteButton.setText("Delete");
        deleteButton.addActionListener(this::deleteButtonActionPerformed);
        deleteButton.setBounds(210, 165, 85, 30);
        getContentPane().add(deleteButton);

        clearButton.setText("Clear");
        clearButton.addActionListener(this::clearButtonActionPerformed);
        clearButton.setBounds(305, 165, 85, 30);
        getContentPane().add(clearButton);

        refreshButton.setText("Refresh");
        refreshButton.addActionListener(this::refreshButtonActionPerformed);
        refreshButton.setBounds(400, 165, 85, 30);
        getContentPane().add(refreshButton);

        lecturerTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lecturerTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(lecturerTable);
        jScrollPane1.setBounds(20, 210, 610, 210);
        getContentPane().add(jScrollPane1);

        countLabel.setText("Total dosen: 0");
        countLabel.setBounds(20, 430, 300, 25);
        getContentPane().add(countLabel);

        setSize(665, 510);
        setResizable(false);
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            viewModel.addLecturer(nidnField.getText(), nameField.getText(), emailField.getText());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "NIDN/NIK sudah terdaftar.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Lecturer selected = getSelectedLecturer();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih dosen terlebih dulu.");
            return;
        }

        try {
            viewModel.updateLecturer(
                    selected.getLecturerId(),
                    nidnField.getText(),
                    nameField.getText(),
                    emailField.getText());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "NIDN/NIK sudah terdaftar.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Lecturer selected = getSelectedLecturer();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih dosen dulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus dosen " + selected.getFullName() + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                viewModel.deleteLecturer(selected.getLecturerId());
                clearForm();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Dosen masih mengampu jadwal kuliah. Hapus jadwal terkait terlebih dulu.");
                } else {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        }
    }

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {
        clearForm();
    }

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            viewModel.loadLecturers();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void lecturerTableMouseClicked(java.awt.event.MouseEvent evt) {
        Lecturer selected = getSelectedLecturer();
        if (selected != null) {
            nidnField.setText(selected.getLecturerNumber());
            nameField.setText(selected.getFullName());
            emailField.setText(selected.getEmail());
        }
    }

    private Lecturer getSelectedLecturer() {
        int viewRow = lecturerTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = lecturerTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (Lecturer lecturer : viewModel.getLecturers()) {
            if (lecturer.getLecturerId() == id) return lecturer;
        }
        return null;
    }

    private void clearForm() {
        nidnField.setText("");
        nameField.setText("");
        emailField.setText("");
        lecturerTable.clearSelection();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new LecturerFrame((User) null).setVisible(true));
    }

    private javax.swing.JButton addButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JLabel countLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JTextField emailField;
    private javax.swing.JLabel emailLabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable lecturerTable;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JTextField nidnField;
    private javax.swing.JLabel nidnLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateButton;
}
