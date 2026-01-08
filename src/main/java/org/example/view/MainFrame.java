package org.example.view;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;

public class MainFrame extends JFrame {

    private VentePanel ventePanel;
    private ProductPanel productPanel;
    private UserPanel userPanel;

    public MainFrame() {
        setTitle("Application - Accueil");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout());

        /* ================= MENU ================= */
        JMenuBar menuBar = new JMenuBar();

        // Menu Utilisateur
        JMenu menuUser = new JMenu("👤 Utilisateur");
        JMenuItem logoutItem = new JMenuItem("🚪 Déconnexion");
        logoutItem.addActionListener(e -> logout());

        menuUser.add(logoutItem);
        menuBar.add(menuUser);

        // Menu Aide
        JMenu menuHelp = new JMenu("❓ Aide");
        JMenuItem aboutItem = new JMenuItem("À propos");
        aboutItem.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        this,
                        "Application de Gestion de Stock\nVersion 1.0",
                        "À propos",
                        JOptionPane.INFORMATION_MESSAGE
                )
        );

        menuHelp.add(aboutItem);
        menuBar.add(menuHelp);
        setJMenuBar(menuBar);

        /* ================= PANELS ================= */
        ventePanel = new VentePanel();
        productPanel = new ProductPanel();
        userPanel = new UserPanel();

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Accueil", createHomePanel());
        tabbedPane.addTab("Produits", productPanel);
        tabbedPane.addTab("Utilisateurs", userPanel);
        tabbedPane.addTab("Ventes", ventePanel);

        // Rafraîchissement automatique selon l’onglet
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int index = tabbedPane.getSelectedIndex();
                String tabName = tabbedPane.getTitleAt(index);

                if ("Ventes".equals(tabName)) {
                    ventePanel.refreshData();
                }

                 else if ("Produits".equals(tabName)) {
                     productPanel.refreshData();
                 }
                 else if ("Utilisateurs".equals(tabName)) {
                      userPanel.refreshData();
                 }
            }
        });

        panel.add(tabbedPane, BorderLayout.CENTER);
        add(panel);
    }

    private JPanel createHomePanel() {
        JPanel homePanel = new JPanel(new BorderLayout());

        JLabel welcomeLabel = new JLabel(
                "Bienvenue dans l'application",
                SwingConstants.CENTER
        );
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 30));
        homePanel.add(welcomeLabel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("🚪 Se déconnecter");
        logoutButton.addActionListener(e -> logout());
        bottomPanel.add(logoutButton);

        homePanel.add(bottomPanel, BorderLayout.SOUTH);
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
