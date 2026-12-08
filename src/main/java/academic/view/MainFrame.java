package academic.view;

import academic.dao.UserDAO;
import academic.model.User;
import academic.viewmodel.LoginViewModel;

public class MainFrame extends javax.swing.JFrame {

    private final User currentUser;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;

        initComponents();
        setLocationRelativeTo(null);

        loginLabel.setText(
            "Login sebagai: " + currentUser.getUsername()
            + " (" + currentUser.getRole() + ")"
        );
    }

    private void initComponents() {
        loginLabel = new javax.swing.JLabel();
        masterLabel = new javax.swing.JLabel();
        processLabel = new javax.swing.JLabel();
        accountLabel = new javax.swing.JLabel();
        facultyButton = new javax.swing.JButton();
        programButton = new javax.swing.JButton();
        periodButton = new javax.swing.JButton();
        studentButton = new javax.swing.JButton();
        lecturerButton = new javax.swing.JButton();
        courseButton = new javax.swing.JButton();
        scheduleButton = new javax.swing.JButton();
        enrollmentButton = new javax.swing.JButton();
        assignmentButton = new javax.swing.JButton();
        gradeButton = new javax.swing.JButton();
        userButton = new javax.swing.JButton();
        logoutButton = new javax.swing.JButton();

        setTitle("SIAKAD - Menu Utama");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);

        loginLabel.setFont(new java.awt.Font("Segoe UI", 1, 14));
        loginLabel.setBounds(20, 15, 500, 25);
        getContentPane().add(loginLabel);

        masterLabel.setFont(new java.awt.Font("Segoe UI", 1, 12));
        masterLabel.setText("DATA MASTER");
        masterLabel.setBounds(20, 55, 200, 25);
        getContentPane().add(masterLabel);

        facultyButton.setText("Fakultas");
        facultyButton.addActionListener(this::facultyButtonActionPerformed);
        facultyButton.setBounds(20, 85, 200, 30);
        getContentPane().add(facultyButton);

        programButton.setText("Program Studi");
        programButton.addActionListener(this::programButtonActionPerformed);
        programButton.setBounds(20, 125, 200, 30);
        getContentPane().add(programButton);

        periodButton.setText("Periode Kuliah");
        periodButton.addActionListener(this::periodButtonActionPerformed);
        periodButton.setBounds(20, 165, 200, 30);
        getContentPane().add(periodButton);

        studentButton.setText("Mahasiswa");
        studentButton.setToolTipText("Dikerjakan Anggota B");
        studentButton.setEnabled(false);
        studentButton.setBounds(20, 205, 200, 30);
        getContentPane().add(studentButton);

        lecturerButton.setText("Dosen");
        lecturerButton.setToolTipText("Dikerjakan Anggota B");
        lecturerButton.setEnabled(false);
        lecturerButton.setBounds(20, 245, 200, 30);
        getContentPane().add(lecturerButton);

        courseButton.setText("Mata Kuliah");
        courseButton.setToolTipText("Dikerjakan Anggota B");
        courseButton.setEnabled(false);
        courseButton.setBounds(20, 285, 200, 30);
        getContentPane().add(courseButton);

        scheduleButton.setText("Jadwal Kuliah");
        scheduleButton.setToolTipText("Dikerjakan Anggota B");
        scheduleButton.setEnabled(false);
        scheduleButton.setBounds(20, 325, 200, 30);
        getContentPane().add(scheduleButton);

        processLabel.setFont(new java.awt.Font("Segoe UI", 1, 12));
        processLabel.setText("PROSES AKADEMIK");
        processLabel.setBounds(250, 55, 200, 25);
        getContentPane().add(processLabel);

        enrollmentButton.setText("KST");
        enrollmentButton.setToolTipText("Dikerjakan Anggota C");
        enrollmentButton.setEnabled(false);
        enrollmentButton.setBounds(250, 85, 200, 30);
        getContentPane().add(enrollmentButton);

        assignmentButton.setText("Tugas");
        assignmentButton.setToolTipText("Dikerjakan Anggota C");
        assignmentButton.setEnabled(false);
        assignmentButton.setBounds(250, 125, 200, 30);
        getContentPane().add(assignmentButton);

        gradeButton.setText("Penilaian dan Hasil Studi");
        gradeButton.setToolTipText("Dikerjakan Anggota C");
        gradeButton.setEnabled(false);
        gradeButton.setBounds(250, 165, 200, 30);
        getContentPane().add(gradeButton);

        accountLabel.setFont(new java.awt.Font("Segoe UI", 1, 12));
        accountLabel.setText("AKUN");
        accountLabel.setBounds(480, 55, 200, 25);
        getContentPane().add(accountLabel);

        userButton.setText("Kelola User");
        userButton.addActionListener(this::userButtonActionPerformed);
        userButton.setBounds(480, 85, 200, 30);
        getContentPane().add(userButton);

        logoutButton.setText("Logout");
        logoutButton.addActionListener(this::logoutButtonActionPerformed);
        logoutButton.setBounds(480, 125, 200, 30);
        getContentPane().add(logoutButton);

        setSize(720, 430);
        setResizable(false);
    }

    private void facultyButtonActionPerformed(java.awt.event.ActionEvent evt) {
        new FacultyFrame(currentUser).setVisible(true);
    }

    private void programButtonActionPerformed(java.awt.event.ActionEvent evt) {
        new StudyProgramFrame(currentUser).setVisible(true);
    }

    private void periodButtonActionPerformed(java.awt.event.ActionEvent evt) {
        new PeriodFrame(currentUser).setVisible(true);
    }

    private void userButtonActionPerformed(java.awt.event.ActionEvent evt) {
        new UserFrame(currentUser).setVisible(true);
    }

    private void logoutButtonActionPerformed(java.awt.event.ActionEvent evt) {
        new LoginFrame(new LoginViewModel(new UserDAO())).setVisible(true);
        dispose();
    }

    private javax.swing.JLabel accountLabel;
    private javax.swing.JButton assignmentButton;
    private javax.swing.JButton courseButton;
    private javax.swing.JButton enrollmentButton;
    private javax.swing.JButton facultyButton;
    private javax.swing.JButton gradeButton;
    private javax.swing.JButton lecturerButton;
    private javax.swing.JLabel loginLabel;
    private javax.swing.JButton logoutButton;
    private javax.swing.JLabel masterLabel;
    private javax.swing.JButton periodButton;
    private javax.swing.JLabel processLabel;
    private javax.swing.JButton programButton;
    private javax.swing.JButton scheduleButton;
    private javax.swing.JButton studentButton;
    private javax.swing.JButton userButton;
}
