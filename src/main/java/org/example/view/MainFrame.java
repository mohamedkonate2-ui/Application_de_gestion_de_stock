package org.example.view;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Application - Accueil");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout());

        // Barre de menu
        JMenuBar menuBar = new JMenuBar();
        JMenu menuUser = new JMenu("Utilisateur");

        JMenuItem logoutItem = new JMenuItem("Déconnexion");
        logoutItem.addActionListener(e -> logout());

        menuUser.add(logoutItem);
        menuBar.add(menuUser);
        setJMenuBar(menuBar);

        // Onglets
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Accueil", createHomePanel());
        tabbedPane.addTab("Produits", new ProductPanel());
        tabbedPane.addTab("Utilisateurs", new UserPanel());
        tabbedPane.addTab("Ventes", new VentePanel());

        panel.add(tabbedPane, BorderLayout.CENTER);
        add(panel);
    }

    private JPanel createHomePanel() {
        JPanel homePanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Bienvenue dans l'application", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        homePanel.add(welcomeLabel, BorderLayout.CENTER);
        return homePanel;
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vous déconnecter ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
