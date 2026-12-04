package com.kampus.pmb.view;

import com.kampus.pmb.dao.MahasiswaDAO;
import com.kampus.pmb.dao.ProgramStudiDAO;
import com.kampus.pmb.model.Mahasiswa;
import com.kampus.pmb.model.ProgramStudi;
import com.kampus.pmb.util.Session;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class MahasiswaFrame extends JFrame {

    private final MahasiswaDAO mahasiswaDAO = new MahasiswaDAO();
    private final DashboardFrame dashboard;
    private final JTextField txtNoPendaftaran = new JTextField();
    private final JTextField txtNik = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbJenisKelamin =
            new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
    private final JTextField txtTempatLahir = new JTextField();
    private final JSpinner spTanggalLahir = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> cmbAgama = new JComboBox<>(new String[]{
        "Islam", "Kristen Protestan", "Katolik", "Hindu", "Buddha", "Konghucu"
    });
    private final JTextArea txtAlamat = new JTextArea(3, 16);
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtAsalSekolah = new JTextField();
    private final JTextField txtNamaOrangTua = new JTextField();
    private final JComboBox<ProgramStudi> cmbProgramStudi = new JComboBox<>();
    private final JComboBox<String> cmbJalurMasuk =
            new JComboBox<>(new String[]{"Reguler", "Prestasi", "Beasiswa"});
    private final JTextField txtCari = new JTextField(20);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"No. Pendaftaran", "Nama", "L/P", "Program Studi", "Tgl Daftar"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblMahasiswa = new JTable(tableModel);
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnCetak = new JButton("Cetak Bukti");
    private final List<Mahasiswa> hasilCari = new ArrayList<>();
    private String noPendaftaranTerpilih;

    public MahasiswaFrame(DashboardFrame dashboard) {
        super("Input Data Pendaftaran Mahasiswa Baru");
        this.dashboard = dashboard;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        aturTanggal();
        add(buatPanelForm(), BorderLayout.WEST);
        add(buatPanelDaftar(), BorderLayout.CENTER);
        tblMahasiswa.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && tblMahasiswa.getSelectedRow() >= 0) {
                pilihMahasiswa();
            }
        });
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                muatDaftar();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                muatDaftar();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                muatDaftar();
            }
        });
        btnSimpan.addActionListener(event -> simpan());
        btnUbah.addActionListener(event -> ubah());
        btnHapus.addActionListener(event -> hapus());
        btnCetak.addActionListener(event -> cetakBukti());
        try {
            muatProgramStudi();
            muatDaftar();
            formBaru();
        } catch (SQLException exception) {
            tampilkanKesalahanDatabase(exception);
        }
    }

    private void aturTanggal() {
        spTanggalLahir.setEditor(new JSpinner.DateEditor(spTanggalLahir, "dd-MM-yyyy"));
        spTanggalLahir.setPreferredSize(new Dimension(180, spTanggalLahir.getPreferredSize().height));
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Data Pribadi"));
        panel.setPreferredSize(new Dimension(450, 0));
        JPanel fields = new JPanel(new GridBagLayout());

        txtNoPendaftaran.setEditable(false);
        int row = 0;
        tambahBaris(fields, row++, "No. Pendaftaran", txtNoPendaftaran);
        tambahBaris(fields, row++, "NIK (16 digit)", txtNik);
        tambahBaris(fields, row++, "Nama Lengkap", txtNama);
        tambahBaris(fields, row++, "Jenis Kelamin", cmbJenisKelamin);
        tambahBaris(fields, row++, "Tempat Lahir", txtTempatLahir);
        tambahBaris(fields, row++, "Tanggal Lahir", spTanggalLahir);
        tambahBaris(fields, row++, "Agama", cmbAgama);
        tambahBaris(fields, row++, "Alamat", new JScrollPane(txtAlamat));
        tambahBaris(fields, row++, "No. HP", txtNoHp);
        tambahBaris(fields, row++, "Email", txtEmail);
        tambahBaris(fields, row++, "Asal Sekolah", txtAsalSekolah);
        tambahBaris(fields, row++, "Nama Orang Tua", txtNamaOrangTua);
        tambahBaris(fields, row++, "Program Studi", cmbProgramStudi);
        tambahBaris(fields, row, "Jalur Masuk", cmbJalurMasuk);
        panel.add(new JScrollPane(fields), BorderLayout.CENTER);

        JButton btnBaru = new JButton("Baru");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        buttons.add(btnBaru);
        buttons.add(btnSimpan);
        buttons.add(btnUbah);
        buttons.add(btnHapus);
        buttons.add(btnCetak);
        panel.add(buttons, BorderLayout.SOUTH);
        btnBaru.addActionListener(event -> formBaru());
        aturAksiForm(false);
        return panel;
    }

    private void tambahBaris(JPanel panel, int row, String label, java.awt.Component input) {
        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = row;
        kiri.anchor = GridBagConstraints.WEST;
        kiri.insets = new Insets(3, 4, 3, 8);
        panel.add(new JLabel(label), kiri);

        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = row;
        kanan.weightx = 1;
        kanan.fill = GridBagConstraints.HORIZONTAL;
        kanan.insets = new Insets(3, 0, 3, 4);
        panel.add(input, kanan);
    }

    private JPanel buatPanelDaftar() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Daftar Pendaftar"));
        JPanel pencarian = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pencarian.add(new JLabel("Cari nama / no. pendaftaran:"));
        pencarian.add(txtCari);
        panel.add(pencarian, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblMahasiswa), BorderLayout.CENTER);
        return panel;
    }

    private void muatProgramStudi() throws SQLException {
        cmbProgramStudi.removeAllItems();
        for (ProgramStudi programStudi : new ProgramStudiDAO().findAll()) {
            cmbProgramStudi.addItem(programStudi);
        }
    }

    private void muatDaftar() {
        try {
            hasilCari.clear();
            hasilCari.addAll(mahasiswaDAO.search(txtCari.getText().trim()));
            tableModel.setRowCount(0);
            for (Mahasiswa mahasiswa : hasilCari) {
                tableModel.addRow(new Object[]{
                    mahasiswa.getNoPendaftaran(),
                    mahasiswa.getNamaLengkap(),
                    mahasiswa.getJenisKelamin().equals("Laki-laki") ? "L" : "P",
                    mahasiswa.getNamaProdi(),
                    mahasiswa.getTanggalDaftar()
                });
            }
        } catch (SQLException exception) {
            tampilkanKesalahanDatabase(exception);
        }
    }

    private void pilihMahasiswa() {
        int baris = tblMahasiswa.convertRowIndexToModel(tblMahasiswa.getSelectedRow());
        if (baris < 0 || baris >= hasilCari.size()) {
            return;
        }
        try {
            Mahasiswa mahasiswa = mahasiswaDAO.findByNo(hasilCari.get(baris).getNoPendaftaran());
            if (mahasiswa != null) {
                isiForm(mahasiswa);
                noPendaftaranTerpilih = mahasiswa.getNoPendaftaran();
                aturAksiForm(true);
            }
        } catch (SQLException exception) {
            tampilkanKesalahanDatabase(exception);
        }
    }

    private void isiForm(Mahasiswa mahasiswa) {
        txtNoPendaftaran.setText(mahasiswa.getNoPendaftaran());
        txtNik.setText(mahasiswa.getNik());
        txtNama.setText(mahasiswa.getNamaLengkap());
        cmbJenisKelamin.setSelectedItem(mahasiswa.getJenisKelamin());
        txtTempatLahir.setText(mahasiswa.getTempatLahir());
        spTanggalLahir.setValue(Date.from(mahasiswa.getTanggalLahir()
                .atStartOfDay(ZoneId.systemDefault()).toInstant()));
        cmbAgama.setSelectedItem(mahasiswa.getAgama());
        txtAlamat.setText(mahasiswa.getAlamat());
        txtNoHp.setText(mahasiswa.getNoHp());
        txtEmail.setText(mahasiswa.getEmail());
        txtAsalSekolah.setText(mahasiswa.getAsalSekolah());
        txtNamaOrangTua.setText(mahasiswa.getNamaOrangTua());
        for (int index = 0; index < cmbProgramStudi.getItemCount(); index++) {
            if (cmbProgramStudi.getItemAt(index).getKode().equals(mahasiswa.getKodeProdi())) {
                cmbProgramStudi.setSelectedIndex(index);
                break;
            }
        }
        cmbJalurMasuk.setSelectedItem(mahasiswa.getJalurMasuk());
    }

    private void formBaru() {
        noPendaftaranTerpilih = null;
        txtNik.setText("");
        txtNama.setText("");
        cmbJenisKelamin.setSelectedIndex(0);
        txtTempatLahir.setText("");
        spTanggalLahir.setValue(new Date());
        cmbAgama.setSelectedIndex(0);
        txtAlamat.setText("");
        txtNoHp.setText("");
        txtEmail.setText("");
        txtAsalSekolah.setText("");
        txtNamaOrangTua.setText("");
        if (cmbProgramStudi.getItemCount() > 0) {
            cmbProgramStudi.setSelectedIndex(0);
        }
        cmbJalurMasuk.setSelectedIndex(0);
        aturAksiForm(false);
        try {
            txtNoPendaftaran.setText(mahasiswaDAO.generateNoPendaftaran());
        } catch (SQLException exception) {
            txtNoPendaftaran.setText("");
            tampilkanKesalahanDatabase(exception);
        }
    }

    private void aturAksiForm(boolean terpilih) {
        btnSimpan.setEnabled(!terpilih);
        btnUbah.setEnabled(terpilih);
        btnHapus.setEnabled(terpilih);
        btnCetak.setEnabled(terpilih);
    }

    private Mahasiswa ambilDariForm() {
        String nik = txtNik.getText().trim();
        if (!nik.matches("\\d{16}")) {
            tampilkanValidasi("NIK harus 16 digit angka.");
            return null;
        }
        if (!wajibDiisi(txtNama.getText(), "Nama")) {
            return null;
        }
        if (!wajibDiisi(txtTempatLahir.getText(), "Tempat lahir")) {
            return null;
        }
        if (!wajibDiisi(txtAlamat.getText(), "Alamat")) {
            return null;
        }
        if (!wajibDiisi(txtAsalSekolah.getText(), "Asal sekolah")) {
            return null;
        }
        LocalDate tanggalLahir = ((Date) spTanggalLahir.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate();
        int umur = LocalDate.now().getYear() - tanggalLahir.getYear();
        if (umur < 15 || umur > 60) {
            tampilkanValidasi("Tanggal lahir tidak wajar (umur " + umur + " tahun).");
            return null;
        }
        String noHp = txtNoHp.getText().trim();
        if (!noHp.matches("0\\d{9,12}")) {
            tampilkanValidasi("No. HP diawali 0 dan berisi 10-13 digit.");
            return null;
        }
        String email = txtEmail.getText().trim();
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {
            tampilkanValidasi("Format email tidak valid.");
            return null;
        }
        ProgramStudi programStudi = (ProgramStudi) cmbProgramStudi.getSelectedItem();
        if (programStudi == null) {
            tampilkanValidasi("Program studi belum tersedia.");
            return null;
        }

        Mahasiswa mahasiswa = new Mahasiswa();
        mahasiswa.setNoPendaftaran(txtNoPendaftaran.getText().trim());
        mahasiswa.setNik(nik);
        mahasiswa.setNamaLengkap(txtNama.getText().trim());
        mahasiswa.setJenisKelamin((String) cmbJenisKelamin.getSelectedItem());
        mahasiswa.setTempatLahir(txtTempatLahir.getText().trim());
        mahasiswa.setTanggalLahir(tanggalLahir);
        mahasiswa.setAgama((String) cmbAgama.getSelectedItem());
        mahasiswa.setAlamat(txtAlamat.getText().trim());
        mahasiswa.setNoHp(noHp);
        mahasiswa.setEmail(email);
        mahasiswa.setAsalSekolah(txtAsalSekolah.getText().trim());
        mahasiswa.setNamaOrangTua(txtNamaOrangTua.getText().trim());
        mahasiswa.setKodeProdi(programStudi.getKode());
        mahasiswa.setJalurMasuk((String) cmbJalurMasuk.getSelectedItem());
        return mahasiswa;
    }

    private boolean wajibDiisi(String nilai, String namaField) {
        if (nilai.trim().isEmpty()) {
            tampilkanValidasi(namaField + " wajib diisi.");
            return false;
        }
        return true;
    }

    private void simpan() {
        Mahasiswa mahasiswa = ambilDariForm();
        if (mahasiswa == null) {
            return;
        }
        mahasiswa.setTanggalDaftar(LocalDateTime.now());
        try {
            mahasiswaDAO.insert(mahasiswa, Session.getPetugas().getId());
            Mahasiswa tersimpan = mahasiswaDAO.findByNo(mahasiswa.getNoPendaftaran());
            muatDaftar();
            dashboard.muatStatistik();
            int pilihan = JOptionPane.showConfirmDialog(this,
                    "Data berhasil disimpan.\nCetak bukti pendaftaran sekarang?",
                    "Simpan berhasil", JOptionPane.YES_NO_OPTION);
            if (pilihan == JOptionPane.YES_OPTION && tersimpan != null) {
                new BuktiPendaftaranDialog(this, tersimpan).setVisible(true);
            }
            formBaru();
        } catch (SQLIntegrityConstraintViolationException exception) {
            JOptionPane.showMessageDialog(this,
                    "NIK atau nomor pendaftaran sudah terdaftar.",
                    "Data duplikat", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException exception) {
            tampilkanKesalahanDatabase(exception);
        }
    }

    private void ubah() {
        Mahasiswa mahasiswa = ambilDariForm();
        if (mahasiswa == null) {
            return;
        }
        mahasiswa.setNoPendaftaran(noPendaftaranTerpilih);
        try {
            Mahasiswa lama = mahasiswaDAO.findByNo(noPendaftaranTerpilih);
            if (lama != null) {
                mahasiswa.setTanggalDaftar(lama.getTanggalDaftar());
            }
            mahasiswaDAO.update(mahasiswa);
            muatDaftar();
            dashboard.muatStatistik();
            formBaru();
            JOptionPane.showMessageDialog(this, "Data berhasil diubah.");
        } catch (SQLIntegrityConstraintViolationException exception) {
            JOptionPane.showMessageDialog(this,
                    "NIK atau nomor pendaftaran sudah terdaftar.",
                    "Data duplikat", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException exception) {
            tampilkanKesalahanDatabase(exception);
        }
    }

    private void hapus() {
        if (noPendaftaranTerpilih == null) {
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus data pendaftaran ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            mahasiswaDAO.delete(noPendaftaranTerpilih);
            muatDaftar();
            dashboard.muatStatistik();
            formBaru();
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
        } catch (SQLException exception) {
            tampilkanKesalahanDatabase(exception);
        }
    }

    private void cetakBukti() {
        if (noPendaftaranTerpilih == null) {
            return;
        }
        try {
            Mahasiswa mahasiswa = mahasiswaDAO.findByNo(noPendaftaranTerpilih);
            if (mahasiswa != null) {
                new BuktiPendaftaranDialog(this, mahasiswa).setVisible(true);
            }
        } catch (SQLException exception) {
            tampilkanKesalahanDatabase(exception);
        }
    }

    private void tampilkanValidasi(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanKesalahanDatabase(SQLException exception) {
        JOptionPane.showMessageDialog(this, "Gagal mengakses database: "
                + exception.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
    }
}
