Build the complete `PendaftaranMahasiswa` desktop application using Java 21+, Maven, manual Java Swing (NO `.form` GUI Builder files), JDBC, and MySQL (`db_pmb`), strictly following the Model–DAO–View architecture.

## 1. MAVEN CONFIGURATION (`pom.xml`)
- `groupId`: `com.kampus`
- `artifactId`: `pendaftaran-mahasiswa`
- `maven.compiler.release`: `21`
- `exec.mainClass`: `com.kampus.pmb.Main`
- Dependency: `com.mysql:mysql-connector-j:9.7.0`

## 2. EXACT PACKAGE & CLASS STRUCTURE (15 CLASSES)
```text
src/main/java/com/kampus/pmb/
├── Main.java
├── config/
│   └── DatabaseConnection.java
├── model/
│   ├── Petugas.java
│   ├── ProgramStudi.java
│   └── Mahasiswa.java
├── util/
│   ├── PasswordUtil.java
│   └── Session.java
├── dao/
│   ├── PetugasDAO.java
│   ├── ProgramStudiDAO.java
│   └── MahasiswaDAO.java
└── view/
    ├── LoginFrame.java
    ├── DashboardFrame.java
    ├── MahasiswaFrame.java
    ├── BuktiPendaftaranDialog.java
    └── RekapFrame.java
    
3. LAYER SPECIFICATIONS
A. config/DatabaseConnection.java
Private constructor.

URL = "jdbc:mysql://localhost:3306/db_pmb?serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&useSSL=false"

USER = "app_pmb", PASSWORD = "PmbApp_2026!"

public static Connection getConnection() throws SQLException

B. model/
Petugas.java: final int id, final String nama, final String username + constructor & getters.

ProgramStudi.java: final String kode, final String nama + constructor, getters, and @Override public String toString() { return kode + " - " + nama; }.

Mahasiswa.java: Fields for all columns (noPendaftaran, nik, namaLengkap, jenisKelamin, tempatLahir, tanggalLahir as LocalDate, agama, alamat, noHp, email, asalSekolah, namaOrangTua, kodeProdi, jalurMasuk, tanggalDaftar as LocalDateTime) plus JOIN display fields (namaProdi, namaPetugas) with full getters and setters.

C. util/
PasswordUtil.java: public static String sha256(String teks) returning 64-character lowercase hex string using MessageDigest.getInstance("SHA-256").

Session.java: Holds private static Petugas petugas with setPetugas(Petugas p), getPetugas(), and clear().

D. dao/ (All queries use PreparedStatement and try-with-resources)
PetugasDAO.java:

public Petugas login(String username, String password) throws SQLException -> queries SELECT id, nama, username FROM petugas WHERE username = ? AND password_hash = ? using PasswordUtil.sha256(password).

ProgramStudiDAO.java:

public List<ProgramStudi> findAll() throws SQLException -> SELECT kode, nama_prodi FROM program_studi ORDER BY nama_prodi.

MahasiswaDAO.java:

Base SELECT_LENGKAP: SELECT m.*, p.nama_prodi, t.nama AS nama_petugas FROM mahasiswa m JOIN program_studi p ON p.kode = m.kode_prodi JOIN petugas t ON t.id = m.id_petugas 

generateNoPendaftaran(): prefix "PMB" + Year.now().getValue() + "-", queries SELECT MAX(no_pendaftaran) FROM mahasiswa WHERE no_pendaftaran LIKE ?, increments sequence formatted as 4 digits (e.g. PMB2026-0001).

insert(Mahasiswa m, int idPetugas): inserts all 15 columns into mahasiswa.

update(Mahasiswa m): updates all fields WHERE no_pendaftaran = ?.

delete(String noPendaftaran): DELETE FROM mahasiswa WHERE no_pendaftaran = ?.

findByNo(String noPendaftaran): SELECT_LENGKAP + "WHERE m.no_pendaftaran = ?".

search(String keyword): SELECT_LENGKAP + "WHERE m.nama_lengkap LIKE ? OR m.no_pendaftaran LIKE ? ORDER BY m.no_pendaftaran DESC".

rekap(String kodeProdi): SELECT_LENGKAP + "WHERE (? IS NULL OR m.kode_prodi = ?) ORDER BY p.nama_prodi, m.nama_lengkap".

E. view/ & Main.java (Pure Manual Java Swing, Indonesian UI)
Main.java: Sets UIManager.getSystemLookAndFeelClassName() inside SwingUtilities.invokeLater and opens new LoginFrame().setVisible(true).

LoginFrame.java:

Title "Login Petugas PMB", header "LOGIN PETUGAS PMB", GridLayout(2,2,8,8) for txtUsername and txtPassword, buttons btnLogin (default button + Enter on txtPassword) and btnKeluar.

Validates non-empty fields -> PetugasDAO.login -> Session.setPetugas(p) -> opens DashboardFrame -> disposes login window.

DashboardFrame.java:

Title "Dashboard - PMB", size 500x340, centered.

North panel (GridLayout(3,1,4,4)): "SISTEM PENDAFTARAN MAHASISWA BARU", "Selamat datang, " + Session.getPetugas().getNama(), and lblTotal ("Total pendaftar saat ini: " + total).

Center panel (GridLayout(3,1,8,8)): btnPendaftaran ("Input Data Pendaftaran"), btnRekap ("Rekap Mahasiswa Baru"), btnLogout ("Logout" with JOptionPane.YES_NO_OPTION).

Public muatStatistik() method updating lblTotal via new MahasiswaDAO().rekap(null).size().

MahasiswaFrame.java:

Title "Input Data Pendaftaran Mahasiswa Baru", size 1050x620, DISPOSE_ON_CLOSE.

Split layout (BorderLayout):

Left (BorderLayout.WEST): Titled "Data Pribadi", GridBagLayout form rows (No. Pendaftaran read-only, NIK (16 digit), Nama Lengkap, Jenis Kelamin [Laki-laki, Perempuan], Tempat Lahir, Tanggal Lahir JSpinner dd-MM-yyyy, Agama [Islam, Kristen Protestan, Katolik, Hindu, Buddha, Konghucu], Alamat JTextArea(3,16) in JScrollPane, No. HP, Email, Asal Sekolah, Nama Orang Tua, Program Studi JComboBox<ProgramStudi>, Jalur Masuk [Reguler, Prestasi, Beasiswa]) + bottom FlowLayout buttons (Baru, Simpan, Ubah, Hapus, Cetak Bukti).

Right (BorderLayout.CENTER): Titled "Daftar Pendaftar", top search (Cari nama / no. pendaftaran: + txtCari), center non-editable JTable (No. Pendaftaran, Nama, L/P, Program Studi, Tgl Daftar). Clicking a row loads record into form (isiForm), disables Simpan, enables Ubah, Hapus, Cetak Bukti.

Validation rules:

NIK: \\d{16} -> "NIK harus 16 digit angka."

Nama, tempat lahir, alamat, asal sekolah: non-empty -> "<Field> wajib diisi."

Age (LocalDate.now().getYear() - tanggalLahir.getYear()): must be 15–60 -> "Tanggal lahir tidak wajar (umur ... tahun)."

No. HP: 0\\d{9,12} -> "No. HP diawali 0 dan berisi 10-13 digit."

Email: optional; if non-empty must match ^[\\w.+-]+@[\\w-]+\\.[\\w.]+$ -> "Format email tidak valid."

Catch SQLIntegrityConstraintViolationException -> "NIK atau nomor pendaftaran sudah terdaftar."

After simpan(): refreshes table & dashboard.muatStatistik(), prompts "Data berhasil disimpan.\nCetak bukti pendaftaran sekarang?" -> opens BuktiPendaftaranDialog if Yes -> resets formBaru().

BuktiPendaftaranDialog.java:

Modal JDialog, title "Bukti Pendaftaran - " + m.getNoPendaftaran(), size 620x720.

JEditorPane (text/html, non-editable) rendering official header (UNIVERSITAS CONTOH, Panitia Penerimaan Mahasiswa Baru, Jl. Pendidikan No. 1, Medan), "BUKTI PENDAFTARAN MAHASISWA BARU", 2-column HTML table of all student fields formatted with Locale.forLanguageTag("id-ID") (dd MMMM yyyy and dd MMMM yyyy HH:mm), HTML-escaped strings (esc()), and signature block with m.getNamaPetugas().

Bottom buttons: Cetak / Simpan PDF (editor.print(null, new MessageFormat("Halaman {0}"))) and Tutup.

RekapFrame.java:

Title "Rekap Pendaftaran Mahasiswa Baru", size 1000x560, DISPOSE_ON_CLOSE.

North: "REKAP PENDAFTARAN MAHASISWA BARU" + filter bar (Program Studi: cmbFilter starting with "Semua Program Studi" followed by ProgramStudiDAO.findAll(), Tampilkan, Cetak Rekap).

Center: non-editable JTable (No, No. Pendaftaran, Nama Lengkap, L/P, Asal Sekolah, Program Studi, Jalur, Tgl Daftar).

South: lblRingkasan (Total pendaftar: X | Laki-laki: Y | Perempuan: Z | Tanggal cetak: dd-MM-yyyy).

cetakRekap() calls tblRekap.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(judul), new MessageFormat(kaki)).