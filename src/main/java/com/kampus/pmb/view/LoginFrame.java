package com.kampus.pmb.view;

import com.kampus.pmb.dao.PetugasDAO;
import com.kampus.pmb.model.Petugas;
import com.kampus.pmb.util.Session;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnLogin = new JButton("Login");
    private final JButton btnKeluar = new JButton("Keluar");

    public LoginFrame() {
        super("Login Petugas PMB");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 250);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        JLabel header = new JLabel("LOGIN PETUGAS PMB", JLabel.CENTER);
        header.setFont(header.getFont().deriveFont(20f));
        add(header, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 2, 8, 8));
        fields.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));
        fields.add(new JLabel("Username"));
        fields.add(txtUsername);
        fields.add(new JLabel("Password"));
        fields.add(txtPassword);
        add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        buttons.add(btnLogin);
        buttons.add(btnKeluar);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin);
        txtPassword.addActionListener(event -> masuk());
        btnLogin.addActionListener(event -> masuk());
        btnKeluar.addActionListener(event -> dispose());
    }

    private void masuk() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Petugas petugas = new PetugasDAO().login(username, password);
            if (petugas == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah.",
                        "Login gagal", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Session.setPetugas(petugas);
            new DashboardFrame().setVisible(true);
            dispose();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this, "Gagal mengakses database: "
                    + exception.getMessage(), "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
