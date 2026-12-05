package com.kampus.pmb.view;

import com.kampus.pmb.model.Mahasiswa;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.MessageFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class BuktiPendaftaranDialog extends JDialog {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");

    public BuktiPendaftaranDialog(JFrame parent, Mahasiswa mahasiswa) {
        super(parent, "Bukti Pendaftaran - " + mahasiswa.getNoPendaftaran(), true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(620, 720);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(8, 8));

        JEditorPane editor = new JEditorPane("text/html", buatHtml(mahasiswa));
        editor.setEditable(false);
        add(new JScrollPane(editor), BorderLayout.CENTER);

        JButton btnCetak = new JButton("Cetak / Simpan PDF");
        JButton btnTutup = new JButton("Tutup");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnCetak);
        buttons.add(btnTutup);
        add(buttons, BorderLayout.SOUTH);
        btnCetak.addActionListener(event -> {
            try {
                editor.print(null, new MessageFormat("Halaman {0}"));
            } catch (java.awt.print.PrinterException exception) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak bukti: "
                        + exception.getMessage(), "Kesalahan cetak", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnTutup.addActionListener(event -> dispose());
    }

    private String buatHtml(Mahasiswa mahasiswa) {
        DateTimeFormatter tanggal = DateTimeFormatter.ofPattern("dd MMMM yyyy", LOCALE_ID);
        DateTimeFormatter tanggalWaktu =
                DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm", LOCALE_ID);
        String tanggalLahir = mahasiswa.getTanggalLahir() == null
                ? "" : mahasiswa.getTanggalLahir().format(tanggal);
        String tanggalDaftar = mahasiswa.getTanggalDaftar() == null
                ? "" : mahasiswa.getTanggalDaftar().format(tanggalWaktu);

        return "<html><body style='font-family: sans-serif; margin: 24px;'>"
                + "<div style='text-align:center; border-bottom:2px solid black; padding-bottom:12px;'>"
                + "<h2>UNIVERSITAS NEGERI MANADO</h2>"
                + "<b>Panitia Penerimaan Mahasiswa Baru</b><br>"
                + "Jl. Pendidikan No. 1, Medan</div>"
                + "<h3 style='text-align:center; margin-top:24px;'>"
                + "BUKTI PENDAFTARAN MAHASISWA BARU</h3>"
                + "<table style='width:100%; border-collapse:collapse;' cellpadding='6'>"
                + baris("No. Pendaftaran", mahasiswa.getNoPendaftaran())
                + baris("NIK", mahasiswa.getNik())
                + baris("Nama Lengkap", mahasiswa.getNamaLengkap())
                + baris("Jenis Kelamin", mahasiswa.getJenisKelamin())
                + baris("Tempat, Tanggal Lahir", mahasiswa.getTempatLahir() + ", " + tanggalLahir)
                + baris("Agama", mahasiswa.getAgama())
                + baris("Alamat", mahasiswa.getAlamat())
                + baris("No. HP", mahasiswa.getNoHp())
                + baris("Email", mahasiswa.getEmail())
                + baris("Asal Sekolah", mahasiswa.getAsalSekolah())
                + baris("Nama Orang Tua", mahasiswa.getNamaOrangTua())
                + baris("Program Studi", mahasiswa.getNamaProdi())
                + baris("Jalur Masuk", mahasiswa.getJalurMasuk())
                + baris("Tanggal Daftar", tanggalDaftar)
                + "</table><br><br><div style='text-align:right;'>"
                + "Medan, " + esc(tanggalDaftar) + "<br>Petugas Pendaftaran<br><br><br><b>"
                + esc(mahasiswa.getNamaPetugas()) + "</b></div></body></html>";
    }

    private String baris(String label, String nilai) {
        return "<tr><td style='width:38%; border-bottom:1px solid #ddd;'><b>"
                + esc(label) + "</b></td><td style='border-bottom:1px solid #ddd;'>"
                + esc(nilai) + "</td></tr>";
    }

    private String esc(String nilai) {
        if (nilai == null) {
            return "";
        }
        return nilai.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}
