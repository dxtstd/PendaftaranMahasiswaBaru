package com.kampus.pmb;

import com.kampus.pmb.view.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                throw new IllegalStateException("Gagal mengatur tampilan aplikasi.", exception);
            }
            new LoginFrame().setVisible(true);
        });
    }
}
