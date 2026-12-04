package com.kampus.pmb.view;

import com.kampus.pmb.dao.MahasiswaDAO;
import com.kampus.pmb.util.Session;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class DashboardFrame extends JFrame {

    private final JLabel lblTotal = new JLabel("Total pendaftar saat ini: 0", JLabel.CENTER);

    public DashboardFrame() {
        super("Dashboard - PMB");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 340);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        JPanel north = new JPanel(new GridLayout(3, 1, 4, 4));
        north.add(new JLabel("SISTEM PENDAFTARAN MAHASISWA BARU", JLabel.CENTER));
        north.add(new JLabel("Selamat datang, " + Session.getPetugas().getNama(), JLabel.CENTER));
        north.add(lblTotal);
        add(north, BorderLayout.NORTH);

        JButton btnPendaftaran = new JButton("Input Data Pendaftaran");
        JButton btnRekap = new JButton("Rekap Mahasiswa Baru");
        JButton btnLogout = new JButton("Logout");
        JPanel center = new JPanel(new GridLayout(3, 1, 8, 8));
        center.add(btnPendaftaran);
        center.add(btnRekap);
        center.add(btnLogout);
        center.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 60, 20, 60));
        add(center, BorderLayout.CENTER);

        btnPendaftaran.addActionListener(event -> new MahasiswaFrame(this).setVisible(true));
        btnRekap.addActionListener(event -> new RekapFrame().setVisible(true));
        btnLogout.addActionListener(event -> logout());
        muatStatistik();
    }

    public void muatStatistik() {
        try {
            int total = new MahasiswaDAO().rekap(null).size();
            lblTotal.setText("Total pendaftar saat ini: " + total);
        } catch (SQLException exception) {
            lblTotal.setText("Total pendaftar saat ini: gagal dimuat");
            JOptionPane.showMessageDialog(this, "Gagal memuat statistik: "
                    + exception.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?",
                "Konfirmasi Logout", JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            Session.clear();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
