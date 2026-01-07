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
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout());

        // Barre de menu
        JMenuBar menuBar = new JMenuBar();

        // Menu Utilisateur
        JMenu menuUser = new JMenu("👤 Utilisateur");
        menuUser.setFont(new Font("Arial", Font.PLAIN, 14));

        JMenuItem logoutItem = new JMenuItem("🚪 Déconnexion");
        logoutItem.setFont(new Font("Arial", Font.PLAIN, 13));
        logoutItem.addActionListener(e -> logout());

        menuUser.add(logoutItem);
        menuBar.add(menuUser);

        // Menu Aide (optionnel)
        JMenu menuHelp = new JMenu("❓ Aide");
        menuHelp.setFont(new Font("Arial", Font.PLAIN, 14));
        JMenuItem aboutItem = new JMenuItem("À propos");
        aboutItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Application de Gestion de Stock\nVersion 1.0",
                    "À propos",
                    JOptionPane.INFORMATION_MESSAGE);
        });
        menuHelp.add(aboutItem);
        menuBar.add(menuHelp);

        setJMenuBar(menuBar);

        // Initialisation des panels
        ventePanel = new VentePanel();
        productPanel = new ProductPanel();
        userPanel = new UserPanel();

        // Onglets
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Accueil", createHomePanel());
        tabbedPane.addTab("Produits", productPanel);
        tabbedPane.addTab("Utilisateurs", userPanel);
        tabbedPane.addTab("Ventes", ventePanel);

        // 🔥 AJOUT : Listener pour rafraîchir quand on change d'onglet
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int selectedIndex = tabbedPane.getSelectedIndex();
                String selectedTab = tabbedPane.getTitleAt(selectedIndex);

                // Rafraîchir l'onglet actif
                switch (selectedTab) {
                    case "Ventes":
                        ventePanel.refreshData();
                        break;
                    case "Produits":
                        // productPanel.refreshData(); // Si vous avez cette méthode
                        break;
                    case "Utilisateurs":
                        // userPanel.refreshData(); // Si vous avez cette méthode
                        break;
                }
            }
        });

        panel.add(tabbedPane, BorderLayout.CENTER);
        add(panel);
    }

    private JPanel createHomePanel() {
        JPanel homePanel = new JPanel(new BorderLayout());

        // Message de bienvenue
        JLabel welcomeLabel = new JLabel("Bienvenue dans l'application", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 30));
        homePanel.add(welcomeLabel, BorderLayout.CENTER);

        // Panneau avec bouton de déconnexion
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("🚪 Se déconnecter");
        logoutButton.setFont(new Font("Arial", Font.PLAIN, 14));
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