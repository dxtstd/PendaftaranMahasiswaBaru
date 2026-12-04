package com.kampus.pmb.dao;

import com.kampus.pmb.config.DatabaseConnection;
import com.kampus.pmb.model.Mahasiswa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

public class MahasiswaDAO {

    private static final String SELECT_LENGKAP = "SELECT m.*, p.nama_prodi, "
            + "t.nama AS nama_petugas FROM mahasiswa m "
            + "JOIN program_studi p ON p.kode = m.kode_prodi "
            + "JOIN petugas t ON t.id = m.id_petugas ";

    public String generateNoPendaftaran() throws SQLException {
        String prefix = "PMB" + Year.now().getValue() + "-";
        String sql = "SELECT MAX(no_pendaftaran) FROM mahasiswa WHERE no_pendaftaran LIKE ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, prefix + "%");
            try (ResultSet result = statement.executeQuery()) {
                int urutan = 1;
                if (result.next()) {
                    String terakhir = result.getString(1);
                    if (terakhir != null) {
                        urutan = Integer.parseInt(terakhir.substring(prefix.length())) + 1;
                    }
                }
                return prefix + String.format("%04d", urutan);
            }
        }
    }

    public void insert(Mahasiswa mahasiswa, int idPetugas) throws SQLException {
        String sql = "INSERT INTO mahasiswa (no_pendaftaran, nik, nama_lengkap, "
                + "jenis_kelamin, tempat_lahir, tanggal_lahir, agama, alamat, no_hp, "
                + "email, asal_sekolah, nama_orang_tua, kode_prodi, jalur_masuk, "
                + "tanggal_daftar, id_petugas) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, mahasiswa.getNoPendaftaran());
            statement.setString(2, mahasiswa.getNik());
            statement.setString(3, mahasiswa.getNamaLengkap());
            statement.setString(4, mahasiswa.getJenisKelamin());
            statement.setString(5, mahasiswa.getTempatLahir());
            statement.setDate(6, java.sql.Date.valueOf(mahasiswa.getTanggalLahir()));
            statement.setString(7, mahasiswa.getAgama());
            statement.setString(8, mahasiswa.getAlamat());
            statement.setString(9, mahasiswa.getNoHp());
            statement.setString(10, mahasiswa.getEmail());
            statement.setString(11, mahasiswa.getAsalSekolah());
            statement.setString(12, mahasiswa.getNamaOrangTua());
            statement.setString(13, mahasiswa.getKodeProdi());
            statement.setString(14, mahasiswa.getJalurMasuk());
            statement.setTimestamp(15, Timestamp.valueOf(mahasiswa.getTanggalDaftar()));
            statement.setInt(16, idPetugas);
            statement.executeUpdate();
        }
    }

    public void update(Mahasiswa mahasiswa) throws SQLException {
        String sql = "UPDATE mahasiswa SET no_pendaftaran = ?, nik = ?, nama_lengkap = ?, "
                + "jenis_kelamin = ?, tempat_lahir = ?, tanggal_lahir = ?, agama = ?, "
                + "alamat = ?, no_hp = ?, email = ?, asal_sekolah = ?, nama_orang_tua = ?, "
                + "kode_prodi = ?, jalur_masuk = ?, tanggal_daftar = ? "
                + "WHERE no_pendaftaran = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, mahasiswa.getNoPendaftaran());
            statement.setString(2, mahasiswa.getNik());
            statement.setString(3, mahasiswa.getNamaLengkap());
            statement.setString(4, mahasiswa.getJenisKelamin());
            statement.setString(5, mahasiswa.getTempatLahir());
            statement.setDate(6, java.sql.Date.valueOf(mahasiswa.getTanggalLahir()));
            statement.setString(7, mahasiswa.getAgama());
            statement.setString(8, mahasiswa.getAlamat());
            statement.setString(9, mahasiswa.getNoHp());
            statement.setString(10, mahasiswa.getEmail());
            statement.setString(11, mahasiswa.getAsalSekolah());
            statement.setString(12, mahasiswa.getNamaOrangTua());
            statement.setString(13, mahasiswa.getKodeProdi());
            statement.setString(14, mahasiswa.getJalurMasuk());
            statement.setTimestamp(15, Timestamp.valueOf(mahasiswa.getTanggalDaftar()));
            statement.setString(16, mahasiswa.getNoPendaftaran());
            statement.executeUpdate();
        }
    }

    public void delete(String noPendaftaran) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE no_pendaftaran = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noPendaftaran);
            statement.executeUpdate();
        }
    }

    public Mahasiswa findByNo(String noPendaftaran) throws SQLException {
        String sql = SELECT_LENGKAP + "WHERE m.no_pendaftaran = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noPendaftaran);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        }
    }

    public List<Mahasiswa> search(String keyword) throws SQLException {
        String sql = SELECT_LENGKAP
                + "WHERE m.nama_lengkap LIKE ? OR m.no_pendaftaran LIKE ? "
                + "ORDER BY m.no_pendaftaran DESC";
        List<Mahasiswa> mahasiswa = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            String nilaiCari = "%" + keyword + "%";
            statement.setString(1, nilaiCari);
            statement.setString(2, nilaiCari);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    mahasiswa.add(map(result));
                }
            }
        }
        return mahasiswa;
    }

    public List<Mahasiswa> rekap(String kodeProdi) throws SQLException {
        String sql = SELECT_LENGKAP + "WHERE (? IS NULL OR m.kode_prodi = ?) "
                + "ORDER BY p.nama_prodi, m.nama_lengkap";
        List<Mahasiswa> mahasiswa = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, kodeProdi);
            statement.setString(2, kodeProdi);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    mahasiswa.add(map(result));
                }
            }
        }
        return mahasiswa;
    }

    private Mahasiswa map(ResultSet result) throws SQLException {
        Mahasiswa mahasiswa = new Mahasiswa();
        mahasiswa.setNoPendaftaran(result.getString("no_pendaftaran"));
        mahasiswa.setNik(result.getString("nik"));
        mahasiswa.setNamaLengkap(result.getString("nama_lengkap"));
        mahasiswa.setJenisKelamin(result.getString("jenis_kelamin"));
        mahasiswa.setTempatLahir(result.getString("tempat_lahir"));
        java.sql.Date tanggalLahir = result.getDate("tanggal_lahir");
        mahasiswa.setTanggalLahir(tanggalLahir == null ? null : tanggalLahir.toLocalDate());
        mahasiswa.setAgama(result.getString("agama"));
        mahasiswa.setAlamat(result.getString("alamat"));
        mahasiswa.setNoHp(result.getString("no_hp"));
        mahasiswa.setEmail(result.getString("email"));
        mahasiswa.setAsalSekolah(result.getString("asal_sekolah"));
        mahasiswa.setNamaOrangTua(result.getString("nama_orang_tua"));
        mahasiswa.setKodeProdi(result.getString("kode_prodi"));
        mahasiswa.setJalurMasuk(result.getString("jalur_masuk"));
        Timestamp tanggalDaftar = result.getTimestamp("tanggal_daftar");
        mahasiswa.setTanggalDaftar(tanggalDaftar == null
                ? null : tanggalDaftar.toLocalDateTime());
        mahasiswa.setNamaProdi(result.getString("nama_prodi"));
        mahasiswa.setNamaPetugas(result.getString("nama_petugas"));
        return mahasiswa;
    }
}
