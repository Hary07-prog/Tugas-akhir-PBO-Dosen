package academic.view;

import academic.dao.StudentDAO;
import academic.dao.StudyProgramDAO;
import academic.model.Student;
import academic.model.StudyProgram;
import academic.model.User;
import academic.viewmodel.StudentViewModel;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class StudentFrame extends javax.swing.JFrame {

    private final StudentViewModel viewModel;
    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"ID", "NIM", "Nama Lengkap", "Tahun Masuk", "Program Studi"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    public StudentFrame(User currentUser) {
        this(new StudentViewModel(new StudentDAO(), new StudyProgramDAO()));
    }

    public StudentFrame(StudentViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);

        studentTable.setModel(tableModel);

        viewModel.addPropertyChangeListener(event -> {
            if ("programs".equals(event.getPropertyName())) {
                renderPrograms();
            } else if ("students".equals(event.getPropertyName())) {
                renderStudents();
            }
        });

        try {
            viewModel.loadPrograms();
            viewModel.loadStudents();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void renderPrograms() {
        programCombo.removeAllItems();
        for (StudyProgram program : viewModel.getPrograms()) {
            programCombo.addItem(program);
        }
    }

    private void renderStudents() {
        tableModel.setRowCount(0);

        for (Student student : viewModel.getStudents()) {
            tableModel.addRow(new Object[]{
                student.getStudentId(),
                student.getStudentNumber(),
                student.getFullName(),
                student.getEntryYear(),
                student.getStudyProgram().getProgramName()
            });
        }

        countLabel.setText("Total mahasiswa: " + viewModel.getStudents().size());
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        nimLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        entryYearLabel = new javax.swing.JLabel();
        yearHintLabel = new javax.swing.JLabel();
        programLabel = new javax.swing.JLabel();
        nimField = new javax.swing.JTextField();
        nameField = new javax.swing.JTextField();
        entryYearField = new javax.swing.JTextField();
        programCombo = new javax.swing.JComboBox<>();
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        studentTable = new javax.swing.JTable();
        countLabel = new javax.swing.JLabel();

        setTitle("Data Mahasiswa");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("Data Mahasiswa");
        titleLabel.setBounds(20, 15, 300, 25);
        getContentPane().add(titleLabel);

        nimLabel.setText("NIM");
        nimLabel.setBounds(20, 55, 120, 25);
        getContentPane().add(nimLabel);
        nimField.setBounds(150, 55, 180, 28);
        getContentPane().add(nimField);

        nameLabel.setText("Nama Lengkap");
        nameLabel.setBounds(20, 90, 120, 25);
        getContentPane().add(nameLabel);
        nameField.setBounds(150, 90, 320, 28);
        getContentPane().add(nameField);

        entryYearLabel.setText("Tahun Masuk");
        entryYearLabel.setBounds(20, 125, 120, 25);
        getContentPane().add(entryYearLabel);
        entryYearField.setBounds(150, 125, 110, 28);
        getContentPane().add(entryYearField);
        yearHintLabel.setText("4 digit angka (2000 - tahun berjalan)");
        yearHintLabel.setBounds(270, 125, 250, 25);
        getContentPane().add(yearHintLabel);

        programLabel.setText("Program Studi");
        programLabel.setBounds(20, 160, 120, 25);
        getContentPane().add(programLabel);
        programCombo.setBounds(150, 160, 320, 28);
        getContentPane().add(programCombo);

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

        studentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                studentTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(studentTable);
        jScrollPane1.setBounds(20, 245, 630, 200);
        getContentPane().add(jScrollPane1);

        countLabel.setText("Total mahasiswa: 0");
        countLabel.setBounds(20, 455, 300, 25);
        getContentPane().add(countLabel);

        setSize(685, 535);
        setResizable(false);
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            viewModel.addStudent(
                    nimField.getText(),
                    nameField.getText(),
                    entryYearField.getText(),
                    (StudyProgram) programCombo.getSelectedItem());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "NIM sudah terdaftar.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Student selected = getSelectedStudent();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih mahasiswa terlebih dulu.");
            return;
        }

        try {
            viewModel.updateStudent(
                    selected.getStudentId(),
                    nimField.getText(),
                    nameField.getText(),
                    entryYearField.getText(),
                    (StudyProgram) programCombo.getSelectedItem());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "NIM sudah terdaftar.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Student selected = getSelectedStudent();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih mahasiswa dulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus mahasiswa " + selected.getFullName() + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                viewModel.deleteStudent(selected.getStudentId());
                clearForm();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Mahasiswa masih memiliki data KST. Hapus data terkait terlebih dulu.");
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
            viewModel.loadPrograms();
            viewModel.loadStudents();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void studentTableMouseClicked(java.awt.event.MouseEvent evt) {
        Student selected = getSelectedStudent();
        if (selected != null) {
            nimField.setText(selected.getStudentNumber());
            nameField.setText(selected.getFullName());
            entryYearField.setText(String.valueOf(selected.getEntryYear()));

            for (int i = 0; i < programCombo.getItemCount(); i++) {
                StudyProgram program = programCombo.getItemAt(i);
                if (program.getProgramId() == selected.getStudyProgram().getProgramId()) {
                    programCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private Student getSelectedStudent() {
        int viewRow = studentTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = studentTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (Student student : viewModel.getStudents()) {
            if (student.getStudentId() == id) return student;
        }
        return null;
    }

    private void clearForm() {
        nimField.setText("");
        nameField.setText("");
        entryYearField.setText("");
        if (programCombo.getItemCount() > 0) {
            programCombo.setSelectedIndex(0);
        }
        studentTable.clearSelection();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new StudentFrame((User) null).setVisible(true));
    }

    private javax.swing.JButton addButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JLabel countLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JTextField entryYearField;
    private javax.swing.JLabel entryYearLabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JTextField nimField;
    private javax.swing.JLabel nimLabel;
    private javax.swing.JComboBox<StudyProgram> programCombo;
    private javax.swing.JLabel programLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JTable studentTable;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateButton;
    private javax.swing.JLabel yearHintLabel;
}
