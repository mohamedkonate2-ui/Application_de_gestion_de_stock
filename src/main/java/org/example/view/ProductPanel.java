package org.example.view;

import org.example.Data_Access_Object.ProductDAO;
import org.example.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class ProductPanel extends JPanel {

    private JTable productTable;
    private DefaultTableModel tableModel;
    private final ProductDAO productDAO;
    private static final int SEUIL_ALERTE = 10; // Seuil d'alerte pour stock faible

    public ProductPanel() {
        setLayout(new BorderLayout());

        // Implémentation concrète du ProductDAO avec connexion MySQL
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
        loadProducts();
    }

    private void initUI() {
        // 🔹 Titre avec indicateur d'alerte
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Gestion des produits", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel alerteLabel = new JLabel("⚠️ Les lignes en rouge indiquent un stock < " + SEUIL_ALERTE, SwingConstants.CENTER);
        alerteLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        alerteLabel.setForeground(new Color(180, 0, 0));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(alerteLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // 🔹 Table des produits (avec colonne ID cachée)
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nom", "Prix Vente", "Stock"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        productTable.setRowHeight(25);

        // Cacher la colonne ID (mais garder les données)
        productTable.getColumnModel().getColumn(0).setMinWidth(0);
        productTable.getColumnModel().getColumn(0).setMaxWidth(0);
        productTable.getColumnModel().getColumn(0).setWidth(0);

        // 🔹 Renderer personnalisé pour l'alerte visuelle
        productTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                // Récupérer le stock (colonne 3)
                Object stockObj = table.getValueAt(row, 3);
                int stock = stockObj instanceof Integer ? (Integer) stockObj : ((Number) stockObj).intValue();

                // 🚨 ALERTE : Colorer en rouge si stock < SEUIL_ALERTE
                if (stock < SEUIL_ALERTE) {
                    if (isSelected) {
                        c.setBackground(new Color(220, 100, 100));
                        c.setForeground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(255, 200, 200));
                        c.setForeground(new Color(139, 0, 0));
                    }
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    if (isSelected) {
                        c.setBackground(table.getSelectionBackground());
                        c.setForeground(table.getSelectionForeground());
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                    setFont(getFont().deriveFont(Font.PLAIN));
                }

                return c;
            }
        });

        add(new JScrollPane(productTable), BorderLayout.CENTER);

        // 🔹 Boutons
        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Ajouter");
        JButton deleteButton = new JButton("Supprimer");
        JButton updateButton = new JButton("Modifier");
        JButton refreshButton = new JButton("Rafraîchir");
        JButton alertButton = new JButton("🔔 Alertes Stock");

        addButton.addActionListener(e -> addProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        updateButton.addActionListener(e -> updateProduct());
        refreshButton.addActionListener(e -> loadProducts());
        alertButton.addActionListener(e -> showLowStockAlert());

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(alertButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Affiche une alerte détaillée des produits en stock faible
     */
    private void showLowStockAlert() {
        try {
            List<Product> lowStockProducts = productDAO.findLowStock(SEUIL_ALERTE);

            if (lowStockProducts.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "✅ Tous les produits ont un stock suffisant (≥ " + SEUIL_ALERTE + ")",
                        "Aucune alerte",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                StringBuilder message = new StringBuilder();
                message.append("⚠️ ALERTE : ").append(lowStockProducts.size())
                        .append(" produit(s) en stock faible :\n\n");

                for (Product product : lowStockProducts) {
                    message.append("• ").append(product.getNom())
                            .append(" : ").append(product.getStockRestant())
                            .append(" unité(s) restante(s)\n");
                }

                message.append("\n⚠️ Seuil d'alerte : ").append(SEUIL_ALERTE).append(" unités");

                JOptionPane.showMessageDialog(this,
                        message.toString(),
                        "Alerte Stock Faible",
                        JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la vérification des stocks : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Méthode publique pour rafraîchir les données depuis l'extérieur
     */
    public void refreshData() {
        loadProducts();
    }

    private void loadProducts() {
        tableModel.setRowCount(0);

        try {
            List<Product> products = productDAO.findAll();

            if (products.isEmpty()) {
                System.out.println("Aucun produit trouvé dans la base de données");
            } else {
                for (Product product : products) {
                    tableModel.addRow(new Object[]{
                            product.getId(),        // Colonne 0 (cachée)
                            product.getNom(),       // Colonne 1
                            String.format("%.2f", product.getPrix()), // ✅ CORRIGÉ
                            product.getStockRestant() // Colonne 3
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des produits : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void addProduct() {
        JTextField nomField = new JTextField();
        JTextField prixField = new JTextField();
        JTextField stockField = new JTextField();

        Object[] message = {
                "Nom du produit :", nomField,
                "Prix de vente :", prixField,
                "Stock initial :", stockField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Ajouter un produit", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                String nom = nomField.getText().trim();
                double prix = Double.parseDouble(prixField.getText().trim());
                int stock = Integer.parseInt(stockField.getText().trim());

                // Validation
                if (nom.isEmpty()) {
                    throw new IllegalArgumentException("Le nom du produit ne peut pas être vide");
                }
                if (prix <= 0) {
                    throw new IllegalArgumentException("Le prix doit être supérieur à 0");
                }
                if (stock < 0) {
                    throw new IllegalArgumentException("Le stock ne peut pas être négatif");
                }

                // ✅ CORRIGÉ : Vérifier si le produit existe déjà
                if (productDAO.findByName(nom).isPresent()) {
                    throw new IllegalArgumentException("Un produit avec ce nom existe déjà");
                }

                // Création du produit via le DAO
                Product product = new Product(nom, prix, stock);
                productDAO.create(product);

                // Alerte si le stock ajouté est déjà faible
                String alertMessage = "Produit ajouté avec succès !";
                if (stock < SEUIL_ALERTE) {
                    alertMessage += "\n\n⚠️ ATTENTION : Le stock est inférieur au seuil d'alerte (" + SEUIL_ALERTE + ")";
                }

                JOptionPane.showMessageDialog(this,
                        alertMessage,
                        "Succès",
                        stock < SEUIL_ALERTE ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);

                loadProducts();

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Veuillez entrer des nombres valides",
                        "Erreur de saisie",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de l'ajout : " + e.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void updateProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un produit à modifier",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ✅ CORRIGÉ : Récupérer l'ID depuis la colonne cachée
        int id = (int) tableModel.getValueAt(row, 0);
        String nomActuel = (String) tableModel.getValueAt(row, 1);
        String prixStr = (String) tableModel.getValueAt(row, 2);
        double prixActuel = Double.parseDouble(prixStr.replace(",", "."));
        int stockActuel = (int) tableModel.getValueAt(row, 3);

        JTextField prixField = new JTextField(String.format("%.2f", prixActuel));
        JTextField stockField = new JTextField(String.valueOf(stockActuel));

        Object[] message = {
                "Produit : " + nomActuel,
                "Prix de vente :", prixField,
                "Stock :", stockField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Modifier le produit", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                double nouveauPrix = Double.parseDouble(prixField.getText().trim().replace(",", "."));
                int nouveauStock = Integer.parseInt(stockField.getText().trim());

                if (nouveauPrix <= 0) {
                    throw new IllegalArgumentException("Le prix doit être supérieur à 0");
                }
                if (nouveauStock < 0) {
                    throw new IllegalArgumentException("Le stock ne peut pas être négatif");
                }

                // ✅ CORRIGÉ : Créer le produit avec l'ID
                Product updatedProduct = new Product(id, nomActuel, nouveauPrix, nouveauStock);
                boolean success = productDAO.update(updatedProduct);

                if (success) {
                    // Alerte si le nouveau stock est faible
                    String successMessage = "Produit modifié avec succès !";
                    if (nouveauStock < SEUIL_ALERTE) {
                        successMessage += "\n\n⚠️ ATTENTION : Le stock est maintenant inférieur au seuil d'alerte (" + SEUIL_ALERTE + ")";
                    }

                    JOptionPane.showMessageDialog(this,
                            successMessage,
                            "Succès",
                            nouveauStock < SEUIL_ALERTE ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
                    loadProducts();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Erreur lors de la modification du produit",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Veuillez entrer des nombres valides",
                        "Erreur de saisie",
                        JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la modification : " + e.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un produit à supprimer",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ✅ CORRIGÉ : Récupérer l'ID et le nom
        int id = (int) tableModel.getValueAt(row, 0);
        String nom = (String) tableModel.getValueAt(row, 1);

        int choice = JOptionPane.showConfirmDialog(this,
                "Supprimer le produit \"" + nom + "\" ?\n\n" +
                        "⚠️ Note : Un produit avec des ventes ne peut pas être supprimé.",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                // ✅ CORRIGÉ : Utiliser delete(int id)
                boolean deleted = productDAO.delete(id);

                if (deleted) {
                    tableModel.removeRow(row);
                    JOptionPane.showMessageDialog(this,
                            "✅ Produit supprimé avec succès !",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Le produit n'a pas pu être supprimé",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (RuntimeException e) {
                // Afficher le message d'erreur détaillé (pour les contraintes de clé étrangère)
                String errorMsg = e.getMessage();
                if (errorMsg != null && errorMsg.contains("foreign key")) {
                    errorMsg = "Impossible de supprimer ce produit car il est référencé dans des ventes.";
                }
                JOptionPane.showMessageDialog(this,
                        errorMsg,
                        "Suppression impossible",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la suppression : " + e.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
}