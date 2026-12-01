package com.pharmacie;

import com.pharmacie.ui.LoginFrame;
import com.pharmacie.util.UI;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        UI.installTheme();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
