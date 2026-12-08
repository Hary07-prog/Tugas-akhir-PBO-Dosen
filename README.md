# SIAKAD Desktop (Java Swing + MariaDB/MySQL)

Aplikasi desktop Sistem Informasi Akademik (**Siakad**) berbasis Java Swing, pola arsitektur **MVVM + DAO**, dan database **MariaDB/MySQL (JDBC)** untuk tugas rancang mata kuliah Pemrograman Berorientasi Objek (TC613B - FTI UKSW).

---

## 1. Prasyarat Alat
- **JDK 17+** (proyek menggunakan `<maven.compiler.release>17</maven.compiler.release>`).
- **Apache NetBeans** (dengan dukungan Maven) atau **Maven CLI**.
- **XAMPP** (Apache + MySQL/MariaDB + phpMyAdmin).

---

## 2. Setup Database (`siakad_db`)
1. Buka **XAMPP Control Panel**, jalankan **Apache** dan **MySQL**.
2. Buka browser ke `http://localhost/phpmyadmin`.
3. Pastikan konfigurasi koneksi di `src/main/java/academic/db/DatabaseConnection.java` sesuai dengan MySQL lokal Anda:
   - URL: `jdbc:mariadb://localhost:3306/siakad_db`
   - User: `root`
   - Password: `""` (kosong, bawaan XAMPP)
4. Buka tab **SQL** di phpMyAdmin (atau import file), jalankan secara berurutan:
   - `database/01_schema.sql` (membuat database `siakad_db` beserta 11 tabel)
   - `database/02_sample_data.sql` (mengisi data contoh untuk seluruh tabel)

---

## 3. Cara Menjalankan Proyek di NetBeans
1. Buka **Apache NetBeans** -> **File > Open Project...** -> pilih folder `Siakad`.
2. Klik kanan project **Siakad** -> **Reload Project**.
3. Klik kanan project **Siakad** -> **Clean and Build** (pastikan koneksi internet aktif saat pertama kali mengunduh dependency `mariadb-java-client 3.5.11` dan `jbcrypt 0.4`).
4. Untuk menguji koneksi database saja, klik kanan `academic/app/ConnectionTest.java` -> **Run File**.
5. Untuk menjalankan aplikasi utama, klik kanan project **Siakad** -> **Run** (atau jalankan `academic/app/Main.java`).
6. Login menggunakan akun contoh:
   - **Username:** `admin`
   - **Password:** `adminSiakad123`

> **Catatan Modul Anggota B:**  
> Tombol modul Anggota B di `MainFrame.java` akan diaktifkan saat tahap integrasi oleh Anggota A. Sebelum diintegrasikan ke `MainFrame`, masing-masing form Anggota B (`StudentFrame`, `LecturerFrame`, `CourseFrame`, `ScheduleFrame`) dapat dijalankan langsung dengan cara klik kanan file Frame tersebut di NetBeans -> **Run File (Shift+F6)**.

---

## 4. Struktur Package dan File

```text
Siakad/
├── pom.xml
├── nbactions.xml
├── README.md
├── database/
│   ├── 01_schema.sql
│   ├── 02_sample_data_bagianA.sql
│   ├── 02_sample_data.sql
│   └── erd.dbml
└── src/main/java/academic/
    ├── app/        Main.java, ConnectionTest.java
    ├── db/         DatabaseConnection.java
    ├── model/      Person (abstract), Student, Lecturer, Course, ClassSchedule,
    │               User, Faculty, StudyProgram, AcademicPeriod
    ├── dao/        CrudDao (interface), StudentDAO, LecturerDAO, CourseDAO, ScheduleDAO,
    │               UserDAO, FacultyDAO, StudyProgramDAO, PeriodDAO
    ├── viewmodel/  StudentViewModel, LecturerViewModel, CourseViewModel, ScheduleViewModel,
    │               LoginViewModel, UserViewModel, FacultyViewModel, StudyProgramViewModel, PeriodViewModel
    └── view/       StudentFrame, LecturerFrame, CourseFrame, ScheduleFrame,
                    LoginFrame, MainFrame, UserFrame, FacultyFrame, StudyProgramFrame, PeriodFrame
```

---

## 5. Ringkasan Modul Anggota B (Data Orang dan Kurikulum)
- **OOP (`Person`, `Student`, `Lecturer`):**
  - `Person` (`abstract`): menyimpan `id` dan `fullName`, serta method abstrak `getIdentityNumber()`.
  - `Student extends Person`: menyimpan object `StudyProgram`, `entryYear`, dan override `getIdentityNumber()` (NIM) serta `toString()`.
  - `Lecturer extends Person`: menyimpan `email`, dan override `getIdentityNumber()` (NIDN/NIK) serta `toString()`.
- **CRUD Mahasiswa (`StudentFrame` / `StudentViewModel` / `StudentDAO`):**
  - Validasi NIM wajib & unik, nama wajib, tahun masuk 4 digit angka (`2000` - tahun berjalan), ComboBox Prodi, dan tabel menampilkan nama program studi hasil `JOIN`.
- **CRUD Dosen (`LecturerFrame` / `LecturerViewModel` / `LecturerDAO`):**
  - Validasi NIDN/NIK wajib & unik, nama wajib, format email valid (mengandung `@` dan `.`), serta penolakan hapus jika masih mengampu jadwal kuliah (FK `RESTRICT`).
- **CRUD Mata Kuliah (`CourseFrame` / `CourseViewModel` / `CourseDAO`):**
  - Validasi kode wajib & unik, nama wajib, dan SKS angka `1` sampai `6`.
- **CRUD Jadwal Kuliah (`ScheduleFrame` / `ScheduleViewModel` / `ScheduleDAO`):**
  - ComboBox Mata Kuliah, Dosen, dan Periode (default periode aktif), nama kelas, ComboBox hari (`Senin`–`Sabtu`), jam mulai & selesai format `HH:mm` (`LocalTime` + `DateTimeParseException`), jam mulai lebih awal dari jam selesai, ruang, kapasitas `> 0`, keunikan `(matkul, periode, kelas)`, serta tabel hasil `JOIN` 3 tabel (`courses`, `lecturers`, `academic_periods`).
