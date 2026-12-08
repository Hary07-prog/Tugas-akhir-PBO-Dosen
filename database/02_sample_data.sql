-- =====================================================================
-- 02_sample_data.sql  |  SIAKAD (TC613B)  |  Anggota A + Anggota B
-- Jalankan setelah 01_schema.sql pada database siakad_db yang masih kosong.
-- Urutan INSERT mengikuti urutan pembuatan tabel (induk dulu, lalu anak).
-- =====================================================================
USE siakad_db;

-- 1. users
-- password admin = adminSiakad123
-- password staff = staffSiakad123
INSERT INTO users (username, password_hash, full_name, role) VALUES
('admin', '$2a$10$xJaMUsju0k8m0wgMzIrhau1OX1JqbKKGPj3MZA2rgOMGUXoayq.eO', 'Administrator', 'ADMIN'),
('staff', '$2a$10$GJKQ6FLj3.emxWQ3H3VPVu.28IBl2cg9/d4nmUtSI7WTjFZvFho0u', 'Staff Akademik', 'STAFF');

-- 2. faculties
INSERT INTO faculties (faculty_code, faculty_name) VALUES
('FTI', 'Fakultas Teknologi Informasi');

-- 3. study_programs
INSERT INTO study_programs (program_code, program_name, faculty_id) VALUES
('TI', 'Teknik Informatika', (SELECT faculty_id FROM faculties WHERE faculty_code = 'FTI')),
('SI', 'Sistem Informasi',   (SELECT faculty_id FROM faculties WHERE faculty_code = 'FTI'));

-- 4. students (Anggota B)
INSERT INTO students (student_number, full_name, entry_year, program_id) VALUES
('672026001', 'Alya Putri',    2026, (SELECT program_id FROM study_programs WHERE program_code = 'TI')),
('672026002', 'Bima Pratama',  2026, (SELECT program_id FROM study_programs WHERE program_code = 'TI')),
('672026003', 'Citra Lestari', 2026, (SELECT program_id FROM study_programs WHERE program_code = 'TI')),
('672026004', 'Dimas Saputra', 2026, (SELECT program_id FROM study_programs WHERE program_code = 'SI')),
('672026005', 'Eka Wijaya',    2026, (SELECT program_id FROM study_programs WHERE program_code = 'SI')),
('672026006', 'Farah Nabila',  2026, (SELECT program_id FROM study_programs WHERE program_code = 'SI'));

-- 5. lecturers (Anggota B)
INSERT INTO lecturers (lecturer_number, full_name, email) VALUES
('0612058801', 'Dr. Budi Santoso, M.Kom.',      'budi.santoso@uksw.edu'),
('0618099002', 'Siti Rahmawati, S.Kom., M.Cs.', 'siti.rahmawati@uksw.edu'),
('0624038503', 'Andi Kurniawan, S.T., M.T.',    'andi.kurniawan@uksw.edu');

-- 6. courses (Anggota B)
INSERT INTO courses (course_code, course_name, credits) VALUES
('TI101', 'Pemrograman Berbasis Object', 3),
('TI102', 'Basis Data',                  3),
('TI103', 'Algoritma dan Struktur Data', 3),
('SI101', 'Jaringan Komputer',           2);

-- 7. academic_periods
INSERT INTO academic_periods (period_name, is_active) VALUES
('2025/2026 Genap',  0),
('2026/2027 Ganjil', 1);

-- 8. class_schedules (Anggota B)
INSERT INTO class_schedules (
    course_id, lecturer_id, period_id, class_name,
    day_of_week, start_time, end_time, room, capacity
) VALUES
(
    (SELECT course_id   FROM courses          WHERE course_code     = 'TI101'),
    (SELECT lecturer_id FROM lecturers        WHERE lecturer_number = '0612058801'),
    (SELECT period_id   FROM academic_periods WHERE period_name     = '2026/2027 Ganjil'),
    'A', 'Senin', '08:00:00', '10:30:00', 'FTI-301', 35
),
(
    (SELECT course_id   FROM courses          WHERE course_code     = 'TI102'),
    (SELECT lecturer_id FROM lecturers        WHERE lecturer_number = '0618099002'),
    (SELECT period_id   FROM academic_periods WHERE period_name     = '2026/2027 Ganjil'),
    'A', 'Selasa', '09:00:00', '11:30:00', 'FTI-302', 35
),
(
    (SELECT course_id   FROM courses          WHERE course_code     = 'TI103'),
    (SELECT lecturer_id FROM lecturers        WHERE lecturer_number = '0612058801'),
    (SELECT period_id   FROM academic_periods WHERE period_name     = '2026/2027 Ganjil'),
    'A', 'Rabu', '13:00:00', '15:30:00', 'FTI-401', 30
),
(
    (SELECT course_id   FROM courses          WHERE course_code     = 'SI101'),
    (SELECT lecturer_id FROM lecturers        WHERE lecturer_number = '0624038503'),
    (SELECT period_id   FROM academic_periods WHERE period_name     = '2026/2027 Ganjil'),
    'A', 'Kamis', '10:00:00', '12:00:00', 'LAB-NET', 30
);

-- 9. enrollments (KST contoh untuk pengujian Anggota C)
INSERT INTO enrollments (student_id, schedule_id) VALUES
(
    (SELECT student_id FROM students WHERE student_number = '672026001'),
    (SELECT schedule_id FROM class_schedules
     WHERE course_id = (SELECT course_id FROM courses WHERE course_code = 'TI101')
       AND period_id = (SELECT period_id FROM academic_periods WHERE period_name = '2026/2027 Ganjil')
       AND class_name = 'A')
),
(
    (SELECT student_id FROM students WHERE student_number = '672026001'),
    (SELECT schedule_id FROM class_schedules
     WHERE course_id = (SELECT course_id FROM courses WHERE course_code = 'TI102')
       AND period_id = (SELECT period_id FROM academic_periods WHERE period_name = '2026/2027 Ganjil')
       AND class_name = 'A')
),
(
    (SELECT student_id FROM students WHERE student_number = '672026002'),
    (SELECT schedule_id FROM class_schedules
     WHERE course_id = (SELECT course_id FROM courses WHERE course_code = 'TI101')
       AND period_id = (SELECT period_id FROM academic_periods WHERE period_name = '2026/2027 Ganjil')
       AND class_name = 'A')
);

-- 10. assignments (contoh tugas untuk pengujian Anggota C)
INSERT INTO assignments (schedule_id, title, description, due_date) VALUES
(
    (SELECT schedule_id FROM class_schedules
     WHERE course_id = (SELECT course_id FROM courses WHERE course_code = 'TI101')
       AND period_id = (SELECT period_id FROM academic_periods WHERE period_name = '2026/2027 Ganjil')
       AND class_name = 'A'),
    'Tugas 1 - OOP Inheritance & Polymorphism',
    'Implementasikan abstract class Person beserta subclass Student dan Lecturer.',
    '2026-12-15'
);

-- 11. grades (1 nilai contoh; sebagian enrollment dibiarkan kosong untuk demo Anggota C)
INSERT INTO grades (enrollment_id, score) VALUES
(
    (SELECT e.enrollment_id
     FROM enrollments e
     JOIN students s ON e.student_id = s.student_id
     JOIN class_schedules cs ON e.schedule_id = cs.schedule_id
     JOIN courses c ON cs.course_id = c.course_id
     JOIN academic_periods p ON cs.period_id = p.period_id
     WHERE s.student_number = '672026001'
       AND c.course_code = 'TI101'
       AND p.period_name = '2026/2027 Ganjil'
       AND cs.class_name = 'A'),
    87.50
);
