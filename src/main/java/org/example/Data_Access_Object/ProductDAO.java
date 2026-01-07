package org.example.Data_Access_Object;

import org.example.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class ProductDAO {

    /**
     * Crée un nouveau produit dans la base de données
     */
    public Product create(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }

        // ✅ Utilisation de prix_vente (nom correct de la colonne dans la BD)
        String sql = "INSERT INTO products (nom, prix_vente, stock_restant) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getNom());
            stmt.setDouble(2, product.getQuantiteEntree());
            stmt.setInt(3, product.getStockRestant());

            stmt.executeUpdate();

            // Récupérer l'ID généré
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                // Note: Product n'a pas de setId, donc on retourne juste le produit
                // Si vous voulez stocker l'ID, ajoutez un champ id dans Product
            }

            return product;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création du produit", e);
        }
    }

    /**
     * Trouve un produit par son nom
     */
    public Optional<Product> findByName(String nom) {
        String sql = "SELECT * FROM products WHERE nom = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nom);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // ✅ Vérifier que le stock n'est pas négatif avant de créer le Product
                int stock = rs.getInt("stock_restant");
                if (stock < 0) {
                    stock = 0; // Corriger les stocks négatifs
                }

                Product product = new Product(
                        rs.getString("nom"),
                        rs.getDouble("prix_vente"),  // ✅ Colonne correcte
                        stock
                );
                return Optional.of(product);
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du produit", e);
        }
    }

    /**
     * Récupère tous les produits
     */
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY nom";
        List<Product> products = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // ✅ Vérifier que le stock n'est pas négatif
                int stock = rs.getInt("stock_restant");
                if (stock < 0) {
                    stock = 0;
                }

                Product product = new Product(
                        rs.getString("nom"),
                        rs.getDouble("prix_vente"),  // ✅ Colonne correcte
                        stock
                );
                products.add(product);
            }

            return products;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des produits", e);
        }
    }

    /**
     * Met à jour un produit existant
     */
    public boolean update(String nom, Product updatedProduct) {
        String sql = "UPDATE products SET prix_vente = ?, stock_restant = ? WHERE nom = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, updatedProduct.getQuantiteEntree());
            stmt.setInt(2, updatedProduct.getStockRestant());
            stmt.setString(3, nom);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du produit", e);
        }
    }

    /**
     * Supprime un produit par son nom
     * Vérifie d'abord s'il n'a pas de ventes associées
     */
    public boolean delete(String nom) {
        // 1. Trouver le produit pour obtenir son ID
        Optional<Product> productOpt = findByName(nom);
        if (!productOpt.isPresent()) {
            return false;
        }
        Product product = productOpt.get();

        // 2. Vérifier s'il a des ventes
        String checkSql = "SELECT COUNT(*) FROM ventes WHERE produit_id = ?";
        String deleteSql = "DELETE FROM products WHERE nom = ?";

        try (Connection conn = getConnection()) {
            // Vérifier les ventes
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, product.getId());
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    int venteCount = rs.getInt(1);
                    if (venteCount > 0) {
                        throw new RuntimeException(
                                "❌ Impossible de supprimer ce produit !\n\n" +
                                        "Raison : Il a " + venteCount + " vente(s) enregistrée(s).\n\n" +
                                        "💡 Suggestion : Utilisez la fonction 'Modifier' pour mettre le stock à 0\n" +
                                        "ou supprimez d'abord les ventes associées."
                        );
                    }
                }
            }

            // Si pas de ventes, supprimer le produit
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setString(1, nom);
                int rowsAffected = deleteStmt.executeUpdate();
                return rowsAffected > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du produit: " + e.getMessage(), e);
        }
    }

    /**
     * Récupère les produits avec stock faible (utilisé pour l'alerte)
     */
    public List<Product> findLowStock(int seuil) {
        String sql = "SELECT * FROM products WHERE stock_restant < ? ORDER BY stock_restant";
        List<Product> products = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, seuil);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                // ✅ Vérifier que le stock n'est pas négatif
                int stock = rs.getInt("stock_restant");
                if (stock < 0) {
                    stock = 0;
                }

                Product product = new Product(
                        rs.getString("nom"),
                        rs.getDouble("prix_vente"),  // ✅ Colonne correcte
                        stock
                );
                products.add(product);
            }

            return products;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche des produits en stock faible", e);
        }
    }

    /**
     * Compte le nombre total de produits
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM products";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du comptage des produits", e);
        }
    }

    /**
     * Vérifie si un produit existe
     */
    public boolean exists(String nom) {
        return findByName(nom).isPresent();
    }

    /**
     * Méthode abstraite à implémenter par les sous-classes
     */
    protected abstract Connection getConnection() throws SQLException;
}