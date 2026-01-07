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

    public VentePanel() {
        setLayout(new BorderLayout());

        // Initialisation des DAOs
        venteDAO = new VenteDAO() {
            @Override
            protected Connection getConnection() throws SQLException {
                String url = "jdbc:mysql://localhost:3306/gestion_stock_v1";
                String user = "root";
                String password = "";
                return DriverManager.getConnection(url, user, password);
            }
        };

        productDAO = new ProductDAO() {
            @Override
            protected Connection getConnection() throws SQLException {
                String url = "jdbc:mysql://localhost:3306/gestion_stock_v1";
                String user = "root";
                String password = "";
                return DriverManager.getConnection(url, user, password);
            }
        };

        initUI();
        loadVentes();
    }

    private void initUI() {
        // Titre
        JLabel titleLabel = new JLabel("Gestion des ventes", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // Table des ventes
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
        add(new JScrollPane(venteTable), BorderLayout.CENTER);

        // Boutons
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Nouvelle Vente");
        JButton deleteButton = new JButton("Supprimer");
        JButton refreshButton = new JButton("Rafraîchir");
        JButton statsButton = new JButton("📊 Statistiques");

        addButton.addActionListener(e -> addVente());
        deleteButton.addActionListener(e -> deleteVente());
        refreshButton.addActionListener(e -> loadVentes());
        statsButton.addActionListener(e -> showStatistics());

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(statsButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void refreshData() {
        loadVentes();
    }

    private void loadVentes() {
        tableModel.setRowCount(0);

        try {
            List<Vente> ventes = venteDAO.findAll();

            if (ventes.isEmpty()) {
                System.out.println("Aucune vente trouvée dans la base de données");
            } else {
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
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des ventes : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void addVente() {
        try {
            // Récupérer la liste des produits disponibles
            List<Product> products = productDAO.findAll();

            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Aucun produit disponible. Veuillez d'abord ajouter des produits.",
                        "Erreur",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Créer un ComboBox avec les produits
            JComboBox<ProductItem> productComboBox = new JComboBox<>();
            for (Product product : products) {
                // Afficher seulement les produits avec stock > 0
                if (product.getStockRestant() > 0) {
                    productComboBox.addItem(new ProductItem(product));
                }
            }

            if (productComboBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "Aucun produit en stock. Veuillez réapprovisionner.",
                        "Stock vide",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            JTextField quantiteField = new JTextField();
            JTextField prixField = new JTextField();

            // Mettre à jour le prix automatiquement quand on sélectionne un produit
            productComboBox.addActionListener(e -> {
                ProductItem selected = (ProductItem) productComboBox.getSelectedItem();
                if (selected != null) {
                    prixField.setText(String.valueOf(selected.product.getQuantiteEntree()));
                }
            });

            // Initialiser le prix avec le premier produit
            if (productComboBox.getItemCount() > 0) {
                ProductItem firstItem = productComboBox.getItemAt(0);
                prixField.setText(String.valueOf(firstItem.product.getQuantiteEntree()));
            }

            Object[] message = {
                    "Sélectionner un produit :", productComboBox,
                    "Quantité :", quantiteField,
                    "Prix unitaire :", prixField
            };

            int option = JOptionPane.showConfirmDialog(this, message,
                    "Enregistrer une vente", JOptionPane.OK_CANCEL_OPTION);

            if (option == JOptionPane.OK_OPTION) {
                ProductItem selectedProduct = (ProductItem) productComboBox.getSelectedItem();
                int quantite = Integer.parseInt(quantiteField.getText().trim());
                double prixUnitaire = Double.parseDouble(prixField.getText().trim());

                // Validation
                if (selectedProduct == null) {
                    throw new IllegalArgumentException("Veuillez sélectionner un produit");
                }
                if (quantite <= 0) {
                    throw new IllegalArgumentException("La quantité doit être supérieure à 0");
                }
                if (prixUnitaire <= 0) {
                    throw new IllegalArgumentException("Le prix doit être supérieur à 0");
                }

                // Vérifier le stock disponible
                Product product = selectedProduct.product;
                if (product.getStockRestant() < quantite) {
                    throw new IllegalArgumentException(
                            "Stock insuffisant !\nStock disponible : " + product.getStockRestant() +
                                    "\nQuantité demandée : " + quantite);
                }

                // ✅ Créer la vente avec l'objet Product complet
                // IMPORTANT : Ne pas appeler product.vendre() ici car le constructeur de Vente le fait déjà
                // et le trigger MySQL mettra aussi à jour le stock
                Vente vente = new Vente(0, product, quantite, prixUnitaire);

                // ⚠️ ANNULER la mise à jour locale du stock car le trigger s'en charge
                product.ajouterStock(quantite); // Remettre le stock pour que le trigger fasse le travail

                venteDAO.create(vente);

                double montantTotal = quantite * prixUnitaire;
                JOptionPane.showMessageDialog(this,
                        "Vente enregistrée avec succès !\n" +
                                "Montant : " + String.format("%.2f", montantTotal) + " FCFA\n" +
                                "Le stock a été mis à jour automatiquement par le trigger MySQL.",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);

                loadVentes();

            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer des nombres valides",
                    "Erreur de saisie",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'enregistrement : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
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
        String produit = (String) tableModel.getValueAt(row, 1);

        int choice = JOptionPane.showConfirmDialog(this,
                "Supprimer la vente du produit \"" + produit + "\" ?\n" +
                        "Le stock sera restauré automatiquement par le trigger MySQL.",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                boolean deleted = venteDAO.delete(id);

                if (deleted) {
                    JOptionPane.showMessageDialog(this,
                            "Vente supprimée avec succès !\nLe stock a été restauré.",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadVentes();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "La vente n'a pas pu être supprimée",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la suppression : " + e.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void showStatistics() {
        try {
            double totalVentes = venteDAO.calculateTotalSales();
            int nombreVentes = venteDAO.count();

            String stats = String.format(
                    "📊 STATISTIQUES DES VENTES\n\n" +
                            "Nombre total de ventes : %d\n" +
                            "Montant total : %.2f FCFA\n" +
                            "Moyenne par vente : %.2f FCFA",
                    nombreVentes,
                    totalVentes,
                    nombreVentes > 0 ? totalVentes / nombreVentes : 0
            );

            JOptionPane.showMessageDialog(this,
                    stats,
                    "Statistiques",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du calcul des statistiques : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Classe interne pour afficher les produits dans le ComboBox
     */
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