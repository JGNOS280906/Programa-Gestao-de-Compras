package src;

import src.ui.RecapApp;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RecapApp().setVisible(true));
    }
}

