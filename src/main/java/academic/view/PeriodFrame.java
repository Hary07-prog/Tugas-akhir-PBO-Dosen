package academic.view;

import academic.dao.PeriodDAO;
import academic.model.AcademicPeriod;
import academic.model.User;
import academic.viewmodel.PeriodViewModel;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class PeriodFrame extends javax.swing.JFrame {

    private PeriodViewModel viewModel;
    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"ID", "Nama Periode", "Status"},
            0
        );

    public PeriodFrame(User currentUser) {
        this(new PeriodViewModel(new PeriodDAO()));
    }

    public PeriodFrame(PeriodViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);

        periodTable.setModel(tableModel);

        viewModel.addPropertyChangeListener(event -> {
            if ("periods".equals(event.getPropertyName())) {
                renderPeriods();
            }
        });

        try {
            viewModel.loadPeriods();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void renderPeriods() {
        tableModel.setRowCount(0);

        for (AcademicPeriod period : viewModel.getPeriods()) {
            tableModel.addRow(new Object[]{
                period.getPeriodId(),
                period.getPeriodName(),
                period.isActive() ? "AKTIF" : "-"
            });
        }

        countLabel.setText(
            "Total periode: " + viewModel.getPeriods().size()
        );
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        activateButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        periodTable = new javax.swing.JTable();
        countLabel = new javax.swing.JLabel();

        setTitle("Data Periode Kuliah");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("Data Periode Kuliah");
        titleLabel.setBounds(20, 15, 300, 25);
        getContentPane().add(titleLabel);

        nameLabel.setText("Nama Periode");
        nameLabel.setBounds(20, 55, 120, 25);
        getContentPane().add(nameLabel);
        nameField.setBounds(150, 55, 300, 28);
        getContentPane().add(nameField);

        addButton.setText("Add");
        addButton.addActionListener(this::addButtonActionPerformed);
        addButton.setBounds(20, 95, 85, 30);
        getContentPane().add(addButton);

        updateButton.setText("Update");
        updateButton.addActionListener(this::updateButtonActionPerformed);
        updateButton.setBounds(115, 95, 85, 30);
        getContentPane().add(updateButton);

        deleteButton.setText("Delete");
        deleteButton.addActionListener(this::deleteButtonActionPerformed);
        deleteButton.setBounds(210, 95, 85, 30);
        getContentPane().add(deleteButton);

        activateButton.setText("Jadikan Aktif");
        activateButton.addActionListener(this::activateButtonActionPerformed);
        activateButton.setBounds(305, 95, 120, 30);
        getContentPane().add(activateButton);

        clearButton.setText("Clear");
        clearButton.addActionListener(this::clearButtonActionPerformed);
        clearButton.setBounds(435, 95, 70, 30);
        getContentPane().add(clearButton);

        refreshButton.setText("Refresh");
        refreshButton.addActionListener(this::refreshButtonActionPerformed);
        refreshButton.setBounds(510, 95, 85, 30);
        getContentPane().add(refreshButton);

        periodTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                periodTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(periodTable);
        jScrollPane1.setBounds(20, 140, 575, 220);
        getContentPane().add(jScrollPane1);

        countLabel.setText("Total periode: 0");
        countLabel.setBounds(20, 370, 300, 25);
        getContentPane().add(countLabel);

        setSize(630, 450);
        setResizable(false);
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            viewModel.addPeriod(nameField.getText());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Nama periode sudah ada.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        AcademicPeriod selected = getSelectedPeriod();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih periode dulu.");
            return;
        }

        try {
            viewModel.updatePeriod(selected.getPeriodId(), nameField.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Nama periode sudah ada.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        AcademicPeriod selected = getSelectedPeriod();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih periode dulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus " + selected.getPeriodName() + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                viewModel.deletePeriod(selected.getPeriodId());
                clearForm();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Periode masih dipakai jadwal kuliah. Hapus jadwal terkait dulu.");
                } else {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        }
    }

    private void activateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        AcademicPeriod selected = getSelectedPeriod();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih periode yang akan diaktifkan.");
            return;
        }

        try {
            viewModel.activatePeriod(selected.getPeriodId());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengaktifkan periode (dibatalkan/rollback): " + ex.getMessage());
        }
    }

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {
        clearForm();
    }

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            this.viewModel.loadPeriods();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void periodTableMouseClicked(java.awt.event.MouseEvent evt) {
        int selectedRow = periodTable.getSelectedRow();

        if (selectedRow >= 0) {
            int modelRow =
                periodTable.convertRowIndexToModel(selectedRow);

            nameField.setText(tableModel.getValueAt(modelRow, 1).toString());
        }
    }

    private AcademicPeriod getSelectedPeriod() {
        int viewRow = periodTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = periodTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (AcademicPeriod p : viewModel.getPeriods()) {
            if (p.getPeriodId() == id) return p;
        }
        return null;
    }

    private void clearForm() {
        nameField.setText("");
        periodTable.clearSelection();
    }

    private javax.swing.JButton activateButton;
    private javax.swing.JButton addButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JLabel countLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JTable periodTable;
    private javax.swing.JButton refreshButton;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateButton;
}
