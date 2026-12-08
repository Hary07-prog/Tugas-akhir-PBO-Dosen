package academic.view;

import academic.dao.CourseDAO;
import academic.dao.LecturerDAO;
import academic.dao.PeriodDAO;
import academic.dao.ScheduleDAO;
import academic.model.AcademicPeriod;
import academic.model.ClassSchedule;
import academic.model.Course;
import academic.model.Lecturer;
import academic.model.User;
import academic.viewmodel.ScheduleViewModel;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ScheduleFrame extends javax.swing.JFrame {

    private final ScheduleViewModel viewModel;
    private final DefaultTableModel tableModel =
        new DefaultTableModel(
            new Object[]{"ID", "Kode", "Mata Kuliah", "Kelas", "Dosen", "Periode", "Hari", "Jam", "Ruang", "Kapasitas"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    public ScheduleFrame(User currentUser) {
        this(new ScheduleViewModel(
                new ScheduleDAO(),
                new CourseDAO(),
                new LecturerDAO(),
                new PeriodDAO()));
    }

    public ScheduleFrame(ScheduleViewModel viewModel) {
        initComponents();

        this.viewModel = viewModel;
        setLocationRelativeTo(null);

        scheduleTable.setModel(tableModel);
        configureTableColumns();

        viewModel.addPropertyChangeListener(event -> {
            switch (event.getPropertyName()) {
                case "courses":
                    renderCourses();
                    break;
                case "lecturers":
                    renderLecturers();
                    break;
                case "periods":
                    renderPeriods();
                    break;
                case "schedules":
                    renderSchedules();
                    break;
                default:
                    break;
            }
        });

        try {
            viewModel.loadAll();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat data: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void configureTableColumns() {
        int[] widths = {40, 65, 170, 50, 155, 115, 60, 90, 65, 65};
        for (int i = 0; i < widths.length; i++) {
            scheduleTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void renderCourses() {
        courseCombo.removeAllItems();
        for (Course course : viewModel.getCourses()) {
            courseCombo.addItem(course);
        }
    }

    private void renderLecturers() {
        lecturerCombo.removeAllItems();
        for (Lecturer lecturer : viewModel.getLecturers()) {
            lecturerCombo.addItem(lecturer);
        }
    }

    private void renderPeriods() {
        periodCombo.removeAllItems();
        for (AcademicPeriod period : viewModel.getPeriods()) {
            periodCombo.addItem(period);
        }
        selectActivePeriod();
    }

    private void selectActivePeriod() {
        for (int i = 0; i < periodCombo.getItemCount(); i++) {
            AcademicPeriod period = periodCombo.getItemAt(i);
            if (period.isActive()) {
                periodCombo.setSelectedIndex(i);
                return;
            }
        }
        if (periodCombo.getItemCount() > 0) {
            periodCombo.setSelectedIndex(0);
        }
    }

    private void renderSchedules() {
        tableModel.setRowCount(0);

        for (ClassSchedule schedule : viewModel.getSchedules()) {
            String timeRange = ScheduleViewModel.TIME_FORMAT.format(schedule.getStartTime())
                    + " - "
                    + ScheduleViewModel.TIME_FORMAT.format(schedule.getEndTime());

            tableModel.addRow(new Object[]{
                schedule.getScheduleId(),
                schedule.getCourse().getCourseCode(),
                schedule.getCourse().getCourseName(),
                schedule.getClassName(),
                schedule.getLecturer().getFullName(),
                schedule.getPeriod().getPeriodName(),
                schedule.getDayOfWeek(),
                timeRange,
                schedule.getRoom(),
                schedule.getCapacity()
            });
        }

        countLabel.setText("Total jadwal: " + viewModel.getSchedules().size());
    }

    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        courseLabel = new javax.swing.JLabel();
        lecturerLabel = new javax.swing.JLabel();
        periodLabel = new javax.swing.JLabel();
        classNameLabel = new javax.swing.JLabel();
        classHintLabel = new javax.swing.JLabel();
        dayLabel = new javax.swing.JLabel();
        startTimeLabel = new javax.swing.JLabel();
        startHintLabel = new javax.swing.JLabel();
        endTimeLabel = new javax.swing.JLabel();
        endHintLabel = new javax.swing.JLabel();
        roomLabel = new javax.swing.JLabel();
        capacityLabel = new javax.swing.JLabel();

        courseCombo = new javax.swing.JComboBox<>();
        lecturerCombo = new javax.swing.JComboBox<>();
        periodCombo = new javax.swing.JComboBox<>();
        classNameField = new javax.swing.JTextField();
        dayCombo = new javax.swing.JComboBox<>();
        startTimeField = new javax.swing.JTextField();
        endTimeField = new javax.swing.JTextField();
        roomField = new javax.swing.JTextField();
        capacityField = new javax.swing.JTextField();

        addButton = new javax.swing.JButton();
        updateButton = new javax.swing.JButton();
        deleteButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        scheduleTable = new javax.swing.JTable();
        countLabel = new javax.swing.JLabel();

        setTitle("Data Jadwal Kuliah");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);

        titleLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        titleLabel.setText("Data Jadwal Kuliah");
        titleLabel.setBounds(20, 15, 300, 25);
        getContentPane().add(titleLabel);

        courseLabel.setText("Mata Kuliah");
        courseLabel.setBounds(20, 55, 100, 25);
        getContentPane().add(courseLabel);
        courseCombo.setBounds(125, 55, 290, 28);
        getContentPane().add(courseCombo);

        lecturerLabel.setText("Dosen");
        lecturerLabel.setBounds(20, 90, 100, 25);
        getContentPane().add(lecturerLabel);
        lecturerCombo.setBounds(125, 90, 290, 28);
        getContentPane().add(lecturerCombo);

        periodLabel.setText("Periode");
        periodLabel.setBounds(20, 125, 100, 25);
        getContentPane().add(periodLabel);
        periodCombo.setBounds(125, 125, 290, 28);
        getContentPane().add(periodCombo);

        classNameLabel.setText("Nama Kelas");
        classNameLabel.setBounds(20, 160, 100, 25);
        getContentPane().add(classNameLabel);
        classNameField.setBounds(125, 160, 110, 28);
        getContentPane().add(classNameField);
        classHintLabel.setText("contoh: A, B");
        classHintLabel.setBounds(245, 160, 130, 25);
        getContentPane().add(classHintLabel);

        dayLabel.setText("Hari");
        dayLabel.setBounds(445, 55, 100, 25);
        getContentPane().add(dayLabel);
        dayCombo.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"}));
        dayCombo.setBounds(550, 55, 160, 28);
        getContentPane().add(dayCombo);

        startTimeLabel.setText("Jam Mulai");
        startTimeLabel.setBounds(445, 90, 100, 25);
        getContentPane().add(startTimeLabel);
        startTimeField.setBounds(550, 90, 100, 28);
        getContentPane().add(startTimeField);
        startHintLabel.setText("HH:mm (misal 08:00)");
        startHintLabel.setBounds(660, 90, 160, 25);
        getContentPane().add(startHintLabel);

        endTimeLabel.setText("Jam Selesai");
        endTimeLabel.setBounds(445, 125, 100, 25);
        getContentPane().add(endTimeLabel);
        endTimeField.setBounds(550, 125, 100, 28);
        getContentPane().add(endTimeField);
        endHintLabel.setText("HH:mm (misal 10:30)");
        endHintLabel.setBounds(660, 125, 160, 25);
        getContentPane().add(endHintLabel);

        roomLabel.setText("Ruang");
        roomLabel.setBounds(445, 160, 100, 25);
        getContentPane().add(roomLabel);
        roomField.setBounds(550, 160, 120, 28);
        getContentPane().add(roomField);

        capacityLabel.setText("Kapasitas");
        capacityLabel.setBounds(685, 160, 70, 25);
        getContentPane().add(capacityLabel);
        capacityField.setBounds(760, 160, 85, 28);
        getContentPane().add(capacityField);

        addButton.setText("Add");
        addButton.addActionListener(this::addButtonActionPerformed);
        addButton.setBounds(20, 205, 85, 30);
        getContentPane().add(addButton);

        updateButton.setText("Update");
        updateButton.addActionListener(this::updateButtonActionPerformed);
        updateButton.setBounds(115, 205, 85, 30);
        getContentPane().add(updateButton);

        deleteButton.setText("Delete");
        deleteButton.addActionListener(this::deleteButtonActionPerformed);
        deleteButton.setBounds(210, 205, 85, 30);
        getContentPane().add(deleteButton);

        clearButton.setText("Clear");
        clearButton.addActionListener(this::clearButtonActionPerformed);
        clearButton.setBounds(305, 205, 85, 30);
        getContentPane().add(clearButton);

        refreshButton.setText("Refresh");
        refreshButton.addActionListener(this::refreshButtonActionPerformed);
        refreshButton.setBounds(400, 205, 85, 30);
        getContentPane().add(refreshButton);

        scheduleTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                scheduleTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(scheduleTable);
        jScrollPane1.setBounds(20, 250, 825, 240);
        getContentPane().add(jScrollPane1);

        countLabel.setText("Total jadwal: 0");
        countLabel.setBounds(20, 500, 300, 25);
        getContentPane().add(countLabel);

        setSize(880, 580);
        setResizable(false);
    }

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            viewModel.addSchedule(
                    (Course) courseCombo.getSelectedItem(),
                    (Lecturer) lecturerCombo.getSelectedItem(),
                    (AcademicPeriod) periodCombo.getSelectedItem(),
                    classNameField.getText(),
                    (String) dayCombo.getSelectedItem(),
                    startTimeField.getText(),
                    endTimeField.getText(),
                    roomField.getText(),
                    capacityField.getText());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this,
                        "Kombinasi mata kuliah, periode, dan nama kelas tersebut sudah ada.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void updateButtonActionPerformed(java.awt.event.ActionEvent evt) {
        ClassSchedule selected = getSelectedSchedule();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih jadwal terlebih dulu.");
            return;
        }

        try {
            viewModel.updateSchedule(
                    selected.getScheduleId(),
                    (Course) courseCombo.getSelectedItem(),
                    (Lecturer) lecturerCombo.getSelectedItem(),
                    (AcademicPeriod) periodCombo.getSelectedItem(),
                    classNameField.getText(),
                    (String) dayCombo.getSelectedItem(),
                    startTimeField.getText(),
                    endTimeField.getText(),
                    roomField.getText(),
                    capacityField.getText());
            clearForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this,
                        "Kombinasi mata kuliah, periode, dan nama kelas tersebut sudah ada.");
            } else {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteButtonActionPerformed(java.awt.event.ActionEvent evt) {
        ClassSchedule selected = getSelectedSchedule();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Pilih jadwal dulu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus jadwal " + selected.getCourse().getCourseName()
                        + " kelas " + selected.getClassName() + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                viewModel.deleteSchedule(selected.getScheduleId());
                clearForm();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1451) {
                    JOptionPane.showMessageDialog(this,
                            "Jadwal masih dipakai di KST atau Tugas. Hapus data terkait terlebih dulu.");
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
            viewModel.loadAll();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void scheduleTableMouseClicked(java.awt.event.MouseEvent evt) {
        ClassSchedule selected = getSelectedSchedule();
        if (selected != null) {
            selectComboItem(courseCombo, c -> c.getCourseId() == selected.getCourse().getCourseId());
            selectComboItem(lecturerCombo, l -> l.getLecturerId() == selected.getLecturer().getLecturerId());
            selectComboItem(periodCombo, p -> p.getPeriodId() == selected.getPeriod().getPeriodId());

            classNameField.setText(selected.getClassName());
            dayCombo.setSelectedItem(selected.getDayOfWeek());
            startTimeField.setText(ScheduleViewModel.TIME_FORMAT.format(selected.getStartTime()));
            endTimeField.setText(ScheduleViewModel.TIME_FORMAT.format(selected.getEndTime()));
            roomField.setText(selected.getRoom());
            capacityField.setText(String.valueOf(selected.getCapacity()));
        }
    }

    private <T> void selectComboItem(javax.swing.JComboBox<T> combo, java.util.function.Predicate<T> matcher) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (matcher.test(combo.getItemAt(i))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private ClassSchedule getSelectedSchedule() {
        int viewRow = scheduleTable.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = scheduleTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        for (ClassSchedule schedule : viewModel.getSchedules()) {
            if (schedule.getScheduleId() == id) return schedule;
        }
        return null;
    }

    private void clearForm() {
        if (courseCombo.getItemCount() > 0) courseCombo.setSelectedIndex(0);
        if (lecturerCombo.getItemCount() > 0) lecturerCombo.setSelectedIndex(0);
        selectActivePeriod();
        classNameField.setText("");
        dayCombo.setSelectedIndex(0);
        startTimeField.setText("");
        endTimeField.setText("");
        roomField.setText("");
        capacityField.setText("");
        scheduleTable.clearSelection();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new ScheduleFrame((User) null).setVisible(true));
    }

    private javax.swing.JButton addButton;
    private javax.swing.JTextField capacityField;
    private javax.swing.JLabel capacityLabel;
    private javax.swing.JLabel classHintLabel;
    private javax.swing.JTextField classNameField;
    private javax.swing.JLabel classNameLabel;
    private javax.swing.JButton clearButton;
    private javax.swing.JLabel countLabel;
    private javax.swing.JComboBox<Course> courseCombo;
    private javax.swing.JLabel courseLabel;
    private javax.swing.JComboBox<String> dayCombo;
    private javax.swing.JLabel dayLabel;
    private javax.swing.JButton deleteButton;
    private javax.swing.JLabel endHintLabel;
    private javax.swing.JTextField endTimeField;
    private javax.swing.JLabel endTimeLabel;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<Lecturer> lecturerCombo;
    private javax.swing.JLabel lecturerLabel;
    private javax.swing.JComboBox<AcademicPeriod> periodCombo;
    private javax.swing.JLabel periodLabel;
    private javax.swing.JButton refreshButton;
    private javax.swing.JTextField roomField;
    private javax.swing.JLabel roomLabel;
    private javax.swing.JTable scheduleTable;
    private javax.swing.JLabel startHintLabel;
    private javax.swing.JTextField startTimeField;
    private javax.swing.JLabel startTimeLabel;
    private javax.swing.JLabel titleLabel;
    private javax.swing.JButton updateButton;
}
