package org.example.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProductPanel extends JPanel {

    private JTable productTable;
    private DefaultTableModel tableModel;

    public ProductPanel() {
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        // 🔹 Titre
        JLabel titleLabel = new JLabel("Gestion des produits", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // 🔹 Table des produits
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nom", "Prix", "Stock"}, 0
        );
        productTable = new JTable(tableModel);
        add(new JScrollPane(productTable), BorderLayout.CENTER);

        // 🔹 Boutons
        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Ajouter");
        JButton deleteButton = new JButton("Supprimer");
        JButton refreshButton = new JButton("Rafraîchir");

        addButton.addActionListener(e -> addProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        refreshButton.addActionListener(e -> loadProducts());

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    // 🔧 Méthodes à connecter au DAO plus tard

    private void loadProducts() {
        tableModel.setRowCount(0);

        // Simulation de données
        tableModel.addRow(new Object[]{1, "Clavier", 50.0, 10});
        tableModel.addRow(new Object[]{2, "Souris", 20.0, 25});
    }

    private void addProduct() {
        JOptionPane.showMessageDialog(this,
                "Ajouter produit (à implémenter)",
                "Info",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez un produit",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.removeRow(row);
    }
}
