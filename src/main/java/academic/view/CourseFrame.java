package academic.view;

import academic.dao.CourseDAO;
import academic.model.Course;
import academic.model.User;
import academic.viewmodel.CourseViewModel;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class CourseFrame extends javax.swing.JFrame {

    private final CourseViewModel viewModel;
    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"ID", "Kode", "Nama Mata Kuliah", "SKS"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    public CourseFrame(User currentUser) {
        this(new CourseViewModel(new CourseDAO()));
    }

    public CourseFrame(CourseViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);

        courseTable.setModel(tableModel);

        viewModel.addPropertyChangeListener(event -> {
            if ("courses".equals(event.getPropertyName())) {
                renderCourses();
            }
        });

        try {
            viewModel.loadCourses();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void renderCourses() {
        tableModel.setRowCount(0);

        for (Course course : viewModel.getCourses()) {
            tableModel.addRow(new Object[]{
                course.getCourseId(),
                course.getCourseCode(),
                course.getCourseName(),
                course.getCredits()
            });
        }

        countLabel.setText("Total mata kuliah: " + viewModel.getCourses().size());
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        codeLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        creditsLabel = new javax.swing.JLabel();
        creditsHintLabel = new javax.swing.JLabel();
        codeField = new javax.swing.JTextField();
        nameField = new javax.swing.JTextField();
        creditsField = new javax.swing.JTextField();
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        courseTable = new javax.swing.JTable();
        countLabel = new javax.swing.JLabel();

        setTitle("Data Mata Kuliah");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("Data Mata Kuliah");
        titleLabel.setBounds(20, 15, 300, 25);
        getContentPane().add(titleLabel);

        codeLabel.setText("Kode Matkul");
        codeLabel.setBounds(20, 55, 120, 25);
        getContentPane().add(codeLabel);
        codeField.setBounds(150, 55, 150, 28);
        getContentPane().add(codeField);

        nameLabel.setText("Nama Matkul");
        nameLabel.setBounds(20, 90, 120, 25);
        getContentPane().add(nameLabel);
        nameField.setBounds(150, 90, 320, 28);
        getContentPane().add(nameField);

        creditsLabel.setText("SKS");
        creditsLabel.setBounds(20, 125, 120, 25);
        getContentPane().add(creditsLabel);
        creditsField.setBounds(150, 125, 90, 28);
        getContentPane().add(creditsField);
        creditsHintLabel.setText("angka 1 sampai 6");
        creditsHintLabel.setBounds(250, 125, 150, 25);
        getContentPane().add(creditsHintLabel);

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

        courseTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                courseTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(courseTable);
        jScrollPane1.setBounds(20, 210, 580, 210);
        getContentPane().add(jScrollPane1);

        countLabel.setText("Total mata kuliah: 0");
        countLabel.setBounds(20, 430, 300, 25);
        getContentPane().add(countLabel);

        setSize(635, 510);
        setResizable(false);
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            viewModel.addCourse(codeField.getText(), nameField.getText(), creditsField.getText());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Kode mata kuliah sudah ada.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Course selected = getSelectedCourse();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih mata kuliah terlebih dulu.");
            return;
        }

        try {
            viewModel.updateCourse(
                    selected.getCourseId(),
                    codeField.getText(),
                    nameField.getText(),
                    creditsField.getText());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Kode mata kuliah sudah ada.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        Course selected = getSelectedCourse();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih mata kuliah dulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus mata kuliah " + selected.getCourseName() + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                viewModel.deleteCourse(selected.getCourseId());
                clearForm();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Mata kuliah masih dipakai di jadwal kuliah. Hapus jadwal terkait terlebih dulu.");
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
            viewModel.loadCourses();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void courseTableMouseClicked(java.awt.event.MouseEvent evt) {
        Course selected = getSelectedCourse();
        if (selected != null) {
            codeField.setText(selected.getCourseCode());
            nameField.setText(selected.getCourseName());
            creditsField.setText(String.valueOf(selected.getCredits()));
        }
    }

    private Course getSelectedCourse() {
        int viewRow = courseTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = courseTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (Course course : viewModel.getCourses()) {
            if (course.getCourseId() == id) return course;
        }
        return null;
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        creditsField.setText("");
        courseTable.clearSelection();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new CourseFrame((User) null).setVisible(true));
    }

    private javax.swing.JButton addButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JTextField codeField;
    private javax.swing.JLabel codeLabel;
    private javax.swing.JLabel countLabel;
    private javax.swing.JTable courseTable;
    private javax.swing.JTextField creditsField;
    private javax.swing.JLabel creditsHintLabel;
    private javax.swing.JLabel creditsLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateButton;
}
