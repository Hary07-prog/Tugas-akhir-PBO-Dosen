package academic.view;

import academic.dao.FacultyDAO;
import academic.model.Faculty;
import academic.model.User;
import academic.viewmodel.FacultyViewModel;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class FacultyFrame extends javax.swing.JFrame {

    private FacultyViewModel viewModel;
    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"ID", "Kode", "Nama Fakultas"},
            0
        );

    public FacultyFrame(User currentUser) {
        this(new FacultyViewModel(new FacultyDAO()));
    }

    public FacultyFrame(FacultyViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);

        facultyTable.setModel(tableModel);

        viewModel.addPropertyChangeListener(event -> {
            if ("faculties".equals(event.getPropertyName())) {
                renderFaculties();
            }
        });

        try {
            viewModel.loadFaculties();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void renderFaculties() {
        tableModel.setRowCount(0);

        for (Faculty faculty : viewModel.getFaculties()) {
            tableModel.addRow(new Object[]{
                faculty.getFacultyId(),
                faculty.getFacultyCode(),
                faculty.getFacultyName()
            });
        }

        countLabel.setText(
            "Total fakultas: " + viewModel.getFaculties().size()
        );
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        codeLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        codeField = new javax.swing.JTextField();
        nameField = new javax.swing.JTextField();
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        facultyTable = new javax.swing.JTable();
        countLabel = new javax.swing.JLabel();

        setTitle("Data Fakultas");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("Data Fakultas");
        titleLabel.setBounds(20, 15, 300, 25);
        getContentPane().add(titleLabel);

        codeLabel.setText("Kode Fakultas");
        codeLabel.setBounds(20, 55, 120, 25);
        getContentPane().add(codeLabel);
        codeField.setBounds(150, 55, 150, 28);
        getContentPane().add(codeField);

        nameLabel.setText("Nama Fakultas");
        nameLabel.setBounds(20, 90, 120, 25);
        getContentPane().add(nameLabel);
        nameField.setBounds(150, 90, 300, 28);
        getContentPane().add(nameField);

        addButton.setText("Add");
        addButton.addActionListener(this::addButtonActionPerformed);
        addButton.setBounds(20, 130, 85, 30);
        getContentPane().add(addButton);

        updateButton.setText("Update");
        updateButton.addActionListener(this::updateButtonActionPerformed);
        updateButton.setBounds(115, 130, 85, 30);
        getContentPane().add(updateButton);

        deleteButton.setText("Delete");
        deleteButton.addActionListener(this::deleteButtonActionPerformed);
        deleteButton.setBounds(210, 130, 85, 30);
        getContentPane().add(deleteButton);

        clearButton.setText("Clear");
        clearButton.addActionListener(this::clearButtonActionPerformed);
        clearButton.setBounds(305, 130, 85, 30);
        getContentPane().add(clearButton);

        refreshButton.setText("Refresh");
        refreshButton.addActionListener(this::refreshButtonActionPerformed);
        refreshButton.setBounds(400, 130, 85, 30);
        getContentPane().add(refreshButton);

        facultyTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                facultyTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(facultyTable);
        jScrollPane1.setBounds(20, 175, 560, 220);
        getContentPane().add(jScrollPane1);

        countLabel.setText("Total fakultas: 0");
        countLabel.setBounds(20, 405, 300, 25);
        getContentPane().add(countLabel);

        setSize(615, 485);
        setResizable(false);
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            viewModel.addFaculty(codeField.getText(), nameField.getText());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Kode fakultas sudah ada!");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Faculty selected = getSelectedFaculty();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih fakultas terlebih dulu.");
            return;
        }

        try {
            viewModel.updateFaculty(selected.getFacultyId(),
                    codeField.getText(), nameField.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Kode fakultas sudah ada!");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Faculty selected = getSelectedFaculty();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih fakultas dulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus " + selected.getFacultyName() + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                viewModel.deleteFaculty(selected.getFacultyId());
                clearForm();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Fakultas masih dipakai program studi. Hapus prodi terkait dulu.");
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
            this.viewModel.loadFaculties();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void facultyTableMouseClicked(java.awt.event.MouseEvent evt) {
        int selectedRow = facultyTable.getSelectedRow();

        if (selectedRow >= 0) {
            int modelRow =
                facultyTable.convertRowIndexToModel(selectedRow);

            codeField.setText(tableModel.getValueAt(modelRow, 1).toString());
            nameField.setText(tableModel.getValueAt(modelRow, 2).toString());
        }
    }

    private Faculty getSelectedFaculty() {
        int viewRow = facultyTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = facultyTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (Faculty f : viewModel.getFaculties()) {
            if (f.getFacultyId() == id) return f;
        }
        return null;
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        facultyTable.clearSelection();
    }

    private javax.swing.JButton addButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JTextField codeField;
    private javax.swing.JLabel codeLabel;
    private javax.swing.JLabel countLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JTable facultyTable;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateButton;
}
