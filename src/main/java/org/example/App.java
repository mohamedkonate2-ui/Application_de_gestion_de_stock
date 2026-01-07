package org.example;

import org.example.view.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // ⚡ Toujours lancer Swing dans le thread Event Dispatch
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
