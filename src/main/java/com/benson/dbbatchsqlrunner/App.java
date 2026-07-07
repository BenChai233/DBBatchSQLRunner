package com.benson.dbbatchsqlrunner;

import com.benson.dbbatchsqlrunner.ui.MainFrame;

import javax.swing.SwingUtilities;

public final class App {
    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
