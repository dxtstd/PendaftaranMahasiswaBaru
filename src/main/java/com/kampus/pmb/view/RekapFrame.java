package com.kampus.pmb.view;

import com.kampus.pmb.dao.MahasiswaDAO;
import com.kampus.pmb.dao.ProgramStudiDAO;
import com.kampus.pmb.model.Mahasiswa;
import com.kampus.pmb.model.ProgramStudi;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.print.PageFormat;
import java.awt.print.PrinterJob;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.text.MessageFormat;

public class RekapFrame extends JFrame {

    private final JComboBox<Object> cmbFilter = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"No", "No. Pendaftaran", "Nama Lengkap", "L/P",
                "Asal Sekolah", "Program Studi", "Jalur", "Tgl Daftar"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRekap = new JTable(tableModel);
    private final JLabel lblRingkasan = new JLabel();

    public RekapFrame() {
        super("Rekap Pendaftaran Mahasiswa Baru");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        add(buatPanelAtas(), BorderLayout.NORTH);
        add(new JScrollPane(tblRekap), BorderLayout.CENTER);
        lblRingkasan.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add(lblRingkasan, BorderLayout.SOUTH);
        try {
            muatProgramStudi();
            muatRekap();
        } catch (SQLException exception) {
            tampilkanKesalahan(exception);
        }
    }

    private JPanel buatPanelAtas() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.add(new JLabel("REKAP PENDAFTARAN MAHASISWA BARU", JLabel.CENTER),
                BorderLayout.NORTH);
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Program Studi:"));
        filter.add(cmbFilter);
        JButton btnTampilkan = new JButton("Tampilkan");
        JButton btnCetak = new JButton("Cetak Rekap");
        filter.add(btnTampilkan);
        filter.add(btnCetak);
        panel.add(filter, BorderLayout.SOUTH);
        btnTampilkan.addActionListener(event -> muatRekap());
        btnCetak.addActionListener(event -> cetakRekap());
        return panel;
    }

    private void muatProgramStudi() throws SQLException {
        cmbFilter.removeAllItems();
        cmbFilter.addItem("Semua Program Studi");
        for (ProgramStudi programStudi : new ProgramStudiDAO().findAll()) {
            cmbFilter.addItem(programStudi);
        }
    }

    private void muatRekap() {
        try {
            Object pilihan = cmbFilter.getSelectedItem();
            String kodeProdi = pilihan instanceof ProgramStudi programStudi
                    ? programStudi.getKode() : null;
            List<Mahasiswa> mahasiswa = new MahasiswaDAO().rekap(kodeProdi);
            tableModel.setRowCount(0);
            int lakiLaki = 0;
            int perempuan = 0;
            DateTimeFormatter formatTanggal = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
            for (int index = 0; index < mahasiswa.size(); index++) {
                Mahasiswa data = mahasiswa.get(index);
                if ("Laki-laki".equals(data.getJenisKelamin())) {
                    lakiLaki++;
                } else if ("Perempuan".equals(data.getJenisKelamin())) {
                    perempuan++;
                }
                tableModel.addRow(new Object[]{
                    index + 1,
                    data.getNoPendaftaran(),
                    data.getNamaLengkap(),
                    "Laki-laki".equals(data.getJenisKelamin()) ? "L" : "P",
                    data.getAsalSekolah(),
                    data.getNamaProdi(),
                    data.getJalurMasuk(),
                    data.getTanggalDaftar() == null
                            ? "" : data.getTanggalDaftar().format(formatTanggal)
                });
            }
            lblRingkasan.setText("Total pendaftar: " + mahasiswa.size()
                    + " | Laki-laki: " + lakiLaki
                    + " | Perempuan: " + perempuan
                    + " | Tanggal cetak: " + java.time.LocalDate.now()
                            .format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        } catch (SQLException exception) {
            tampilkanKesalahan(exception);
        }
    }

    private void cetakRekap() {
        String judul = "Rekap Pendaftaran Mahasiswa Baru";
        String kaki = "Dicetak pada " + java.time.LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy")) + " | Halaman {0}";
        try {
            PrinterJob printerJob = PrinterJob.getPrinterJob();
            PageFormat pageFormat = printerJob.defaultPage();
            pageFormat.setOrientation(PageFormat.LANDSCAPE);
            printerJob.setPrintable(tblRekap.getPrintable(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(judul), new MessageFormat(kaki)), pageFormat);
            if (printerJob.printDialog()) {
                printerJob.print();
            }
        } catch (java.awt.print.PrinterException exception) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak rekap: "
                    + exception.getMessage(), "Kesalahan cetak", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanKesalahan(SQLException exception) {
        JOptionPane.showMessageDialog(this, "Gagal mengakses database: "
                + exception.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
    }
}
