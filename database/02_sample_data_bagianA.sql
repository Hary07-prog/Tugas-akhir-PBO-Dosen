-- =====================================================================
-- 02_sample_data_bagianA.sql  |  data contoh milik modul Anggota A
-- Anggota B menambahkan data contoh mahasiswa, dosen, matkul, jadwal, dst.
-- (gabungkan jadi 02_sample_data.sql; urutan INSERT = urutan CREATE TABLE)
-- =====================================================================
USE siakad_db;

-- users: password admin = adminSiakad123 (hash BCrypt dari slide materi 15)
INSERT INTO users (username, password_hash, full_name, role) VALUES
('admin', '$2a$10$xJaMUsju0k8m0wgMzIrhau1OX1JqbKKGPj3MZA2rgOMGUXoayq.eO', 'Administrator', 'ADMIN');

INSERT INTO faculties (faculty_code, faculty_name) VALUES
('FTI', 'Fakultas Teknologi Informasi');

INSERT INTO study_programs (program_code, program_name, faculty_id) VALUES
('TI', 'Teknik Informatika', (SELECT faculty_id FROM faculties WHERE faculty_code = 'FTI')),
('SI', 'Sistem Informasi',   (SELECT faculty_id FROM faculties WHERE faculty_code = 'FTI'));

INSERT INTO academic_periods (period_name, is_active) VALUES
('2025/2026 Genap', 0),
('2026/2027 Ganjil', 1);
