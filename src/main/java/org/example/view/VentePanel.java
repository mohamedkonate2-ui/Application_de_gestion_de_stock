package org.example.view;

import org.example.Data_Access_Object.ProductDAO;
import org.example.Data_Access_Object.VenteDAO;
import org.example.model.Product;
import org.example.model.Vente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class VentePanel extends JPanel {

    private JTable venteTable;
    private DefaultTableModel tableModel;
    private final VenteDAO venteDAO;
    private final ProductDAO productDAO;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // 🔹 Constantes pour la configuration DB
    private static final String DB_URL = "jdbc:mysql://localhost:3306/gestion_stock_v1";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public VentePanel() {
        setLayout(new BorderLayout());

        venteDAO = new VenteDAO() {
            @Override
            protected Connection getConnection() throws SQLException {
                return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
        };

        productDAO = new ProductDAO() {
            @Override
            protected Connection getConnection() throws SQLException {
                return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
        };

        initUI();
        loadVentes();
    }

    private void initUI() {
        JLabel titleLabel = new JLabel("Gestion des ventes", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Produit", "Quantité", "Prix Unitaire", "Montant Total", "Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        venteTable = new JTable(tableModel);
        venteTable.setRowHeight(25);
        venteTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(venteTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Nouvelle Vente");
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

    private void loadVentes() {
        tableModel.setRowCount(0);

        try {
            List<Vente> ventes = venteDAO.findAll();

            for (Vente vente : ventes) {
                tableModel.addRow(new Object[]{
                        vente.getId(),
                        vente.getNomProduit(),
                        vente.getQuantite(),
                        String.format("%.2f", vente.getPrixUnitaire()),
                        String.format("%.2f", vente.getMontantTotal()),
                        vente.getDateVente().format(dateFormatter)
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des ventes : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addVente() {
        try {
            List<Product> products = productDAO.findAll();
            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Aucun produit disponible",
                        "Erreur",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            JComboBox<ProductItem> productComboBox = new JComboBox<>();
            for (Product p : products) {
                if (p.getStockRestant() > 0) {
                    productComboBox.addItem(new ProductItem(p));
                }
            }

            if (productComboBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "Aucun produit en stock",
                        "Erreur",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            JTextField quantiteField = new JTextField();
            JTextField prixField = new JTextField();

            productComboBox.addActionListener(e -> {
                ProductItem item = (ProductItem) productComboBox.getSelectedItem();
                if (item != null) {
                    prixField.setText(String.valueOf(item.product.getPrix()));
                }
            });

            // Initialiser le prix du premier produit
            prixField.setText(String.valueOf(productComboBox.getItemAt(0).product.getPrix()));

            Object[] message = {
                    "Produit :", productComboBox,
                    "Quantité :", quantiteField,
                    "Prix unitaire :", prixField
            };

            int option = JOptionPane.showConfirmDialog(this, message,
                    "Nouvelle vente", JOptionPane.OK_CANCEL_OPTION);

            if (option != JOptionPane.OK_OPTION) return;

            ProductItem selected = (ProductItem) productComboBox.getSelectedItem();
            if (selected == null) {
                throw new IllegalStateException("Aucun produit sélectionné");
            }

            int quantite = Integer.parseInt(quantiteField.getText().trim());
            double prixUnitaire = Double.parseDouble(prixField.getText().trim());

            // Validations
            if (quantite <= 0) {
                throw new IllegalArgumentException("La quantité doit être positive");
            }
            if (prixUnitaire <= 0) {
                throw new IllegalArgumentException("Le prix doit être positif");
            }
            if (selected.product.getStockRestant() < quantite) {
                throw new IllegalArgumentException(
                        String.format("Stock insuffisant (disponible : %d)",
                                selected.product.getStockRestant())
                );
            }

            // ✅ CORRIGÉ : Créer la vente avec l'ID du produit
            Vente vente = new Vente(
                    selected.product.getId(),      // ✅ ID du produit (clé étrangère)
                    selected.product.getNom(),     // Nom du produit
                    quantite,                      // Quantité vendue
                    prixUnitaire                   // Prix unitaire
            );

            // TODO : Implémenter une transaction pour garantir l'atomicité
            // 1. Créer la vente
            venteDAO.create(vente);

            // 2. Décrémenter le stock (à faire dans une transaction idéalement)
            Product produit = selected.product;
            produit.setStockRestant(produit.getStockRestant() - quantite);
            productDAO.update(produit);

            JOptionPane.showMessageDialog(this,
                    "Vente enregistrée avec succès",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);

            loadVentes();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer des valeurs numériques valides",
                    "Erreur de saisie",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'enregistrement : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void deleteVente() {
        int row = venteTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner une vente à supprimer",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        String nomProduit = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment supprimer la vente #" + id + " (" + nomProduit + ") ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            venteDAO.delete(id);
            JOptionPane.showMessageDialog(this,
                    "Vente supprimée avec succès",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            loadVentes();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la suppression : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ✅ Méthode publique unifiée
    public void refreshData() {
        loadVentes();
    }

    private static class ProductItem {
        private final Product product;

        public ProductItem(Product product) {
            this.product = product;
        }

        @Override
        public String toString() {
            return product.getNom() + " (Stock: " + product.getStockRestant() + ")";
        }
    }
}