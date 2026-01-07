package org.example.view;

import org.example.Data_Access_Object.VenteDAO;
import org.example.model.Vente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class VentePanel extends JPanel {

    private JTable venteTable;
    private DefaultTableModel tableModel;
    private VenteDAO venteDAO;

    public VentePanel() {
        setLayout(new BorderLayout());
        venteDAO = new VenteDAO() { // implémentation concrète ou mock pour tests
            @Override
            protected java.sql.Connection getConnection() {
                return null; // à remplacer par une connexion réelle ou mock
            }
        };

        initUI();
        loadVentes();
    }

    private void initUI() {
        // 🔹 Titre
        JLabel titleLabel = new JLabel("Gestion des ventes", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // 🔹 Table des ventes
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Produit", "Quantité", "Prix Unitaire", "Montant Total", "Date"}, 0
        );
        venteTable = new JTable(tableModel);
        add(new JScrollPane(venteTable), BorderLayout.CENTER);

        // 🔹 Boutons
        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Ajouter");
        JButton deleteButton = new JButton("Supprimer");
        JButton refreshButton = new JButton("Rafraîchir");

        addButton.addActionListener(e -> addVente());
        deleteButton.addActionListener(e -> deleteVente());
        refreshButton.addActionListener(e -> loadVentes());

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    // 🔧 Méthodes CRUD

    private void loadVentes() {
        tableModel.setRowCount(0);

        // Simulation de données, à remplacer par DAO réel
        tableModel.addRow(new Object[]{1, "Clavier", 2, 50.0, 100.0, "2026-01-07 10:00"});
        tableModel.addRow(new Object[]{2, "Souris", 1, 20.0, 20.0, "2026-01-07 11:00"});
    }

    private void addVente() {
        JTextField produitField = new JTextField();
        JTextField quantiteField = new JTextField();
        JTextField prixField = new JTextField();

        Object[] message = {
                "Produit :", produitField,
                "Quantité :", quantiteField,
                "Prix Unitaire :", prixField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Ajouter vente", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                String nomProduit = produitField.getText();
                int quantite = Integer.parseInt(quantiteField.getText());
                double prix = Double.parseDouble(prixField.getText());

                Vente vente = new Vente(0, nomProduit, quantite, prix);
                venteDAO.create(vente); // à connecter à MySQL réel
                loadVentes();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de l'ajout de la vente : " + e.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteVente() {
        int row = venteTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez une vente",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        int choice = JOptionPane.showConfirmDialog(this,
                "Supprimer cette vente ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                // TODO: ajouter deleteVente(id) dans VenteDAO
                // venteDAO.deleteVente(id);
                tableModel.removeRow(row);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la suppression : " + e.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
