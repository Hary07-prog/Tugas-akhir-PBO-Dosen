package academic.view;

import academic.dao.FacultyDAO;
import academic.dao.StudyProgramDAO;
import academic.model.Faculty;
import academic.model.StudyProgram;
import academic.model.User;
import academic.viewmodel.StudyProgramViewModel;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class StudyProgramFrame extends javax.swing.JFrame {

    private StudyProgramViewModel viewModel;
    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"ID", "Kode", "Nama Program Studi", "Fakultas"},
            0
        );

    public StudyProgramFrame(User currentUser) {
        this(new StudyProgramViewModel(new StudyProgramDAO(), new FacultyDAO()));
    }

    public StudyProgramFrame(StudyProgramViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);

        programTable.setModel(tableModel);

        viewModel.addPropertyChangeListener(event -> {
            if ("faculties".equals(event.getPropertyName())) {
                renderFaculties();
            } else if ("programs".equals(event.getPropertyName())) {
                renderPrograms();
            }
        });

        try {
            viewModel.loadFaculties();   
            viewModel.loadPrograms();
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
        facultyCombo.removeAllItems();

        for (Faculty faculty : viewModel.getFaculties()) {
            facultyCombo.addItem(faculty);
        }
    }

    private void renderPrograms() {
        tableModel.setRowCount(0);

        for (StudyProgram program : viewModel.getPrograms()) {
            tableModel.addRow(new Object[]{
                program.getProgramId(),
                program.getProgramCode(),
                program.getProgramName(),
                program.getFaculty().getFacultyName()
            });
        }

        countLabel.setText(
            "Total program studi: " + viewModel.getPrograms().size()
        );
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        codeLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        facultyLabel = new javax.swing.JLabel();
        codeField = new javax.swing.JTextField();
        nameField = new javax.swing.JTextField();
        facultyCombo = new javax.swing.JComboBox<>();
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        programTable = new javax.swing.JTable();
        countLabel = new javax.swing.JLabel();

        setTitle("Data Program Studi");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("Data Program Studi");
        titleLabel.setBounds(20, 15, 300, 25);
        getContentPane().add(titleLabel);

        codeLabel.setText("Kode Prodi");
        codeLabel.setBounds(20, 55, 120, 25);
        getContentPane().add(codeLabel);
        codeField.setBounds(150, 55, 150, 28);
        getContentPane().add(codeField);

        nameLabel.setText("Nama Prodi");
        nameLabel.setBounds(20, 90, 120, 25);
        getContentPane().add(nameLabel);
        nameField.setBounds(150, 90, 300, 28);
        getContentPane().add(nameField);

        facultyLabel.setText("Fakultas");
        facultyLabel.setBounds(20, 125, 120, 25);
        getContentPane().add(facultyLabel);
        facultyCombo.setBounds(150, 125, 300, 28);
        getContentPane().add(facultyCombo);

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

        programTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                programTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(programTable);
        jScrollPane1.setBounds(20, 210, 600, 200);
        getContentPane().add(jScrollPane1);

        countLabel.setText("Total program studi: 0");
        countLabel.setBounds(20, 420, 300, 25);
        getContentPane().add(countLabel);

        setSize(655, 500);
        setResizable(false);
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            viewModel.addProgram(codeField.getText(), nameField.getText(),
                    (Faculty) facultyCombo.getSelectedItem());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Kode program studi sudah ada.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        StudyProgram selected = getSelectedProgram();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih program studi dulu.");
            return;
        }

        try {
            viewModel.updateProgram(selected.getProgramId(),
                    codeField.getText(), nameField.getText(),
                    (Faculty) facultyCombo.getSelectedItem());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Kode program studi sudah ada.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        StudyProgram selected = getSelectedProgram();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih program studi dulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus " + selected.getProgramName() + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                viewModel.deleteProgram(selected.getProgramId());
                clearForm();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Program studi masih dipakai mahasiswa. Hapus data terkait terlebih dulu.");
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
            this.viewModel.loadPrograms();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void programTableMouseClicked(java.awt.event.MouseEvent evt) {
        StudyProgram selected = getSelectedProgram();

        if (selected != null) {
            codeField.setText(selected.getProgramCode());
            nameField.setText(selected.getProgramName());

            // pilih fakultas yang sesuai di ComboBox
            for (int i = 0; i < facultyCombo.getItemCount(); i++) {
                Faculty f = facultyCombo.getItemAt(i);
                if (f.getFacultyId() == selected.getFaculty().getFacultyId()) {
                    facultyCombo.setSelectedIndex(i);
                }
            }
        }
    }

    private StudyProgram getSelectedProgram() {
        int viewRow = programTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = programTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (StudyProgram p : viewModel.getPrograms()) {
            if (p.getProgramId() == id) return p;
        }
        return null;
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        programTable.clearSelection();
    }

    private javax.swing.JButton addButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JTextField codeField;
    private javax.swing.JLabel codeLabel;
    private javax.swing.JLabel countLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JComboBox<Faculty> facultyCombo;
    private javax.swing.JLabel facultyLabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JTable programTable;
    private javax.swing.JButton refreshButton;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateButton;
}
