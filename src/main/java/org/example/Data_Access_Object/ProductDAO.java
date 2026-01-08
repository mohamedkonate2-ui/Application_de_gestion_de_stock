package org.example.Data_Access_Object;

import org.example.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class ProductDAO {

    // ================= CREATE =================
    public Product create(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }

        String sql = "INSERT INTO products (nom, prix_vente, stock_restant) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getNom());
            stmt.setDouble(2, product.getPrix());
            stmt.setInt(3, product.getStockRestant());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
            }

            return product;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création du produit", e);
        }
    }

    // ✅ Version avec connexion fournie (pour transactions)
    public Product create(Product product, Connection conn) throws SQLException {
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }

        String sql = "INSERT INTO products (nom, prix_vente, stock_restant) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getNom());
            stmt.setDouble(2, product.getPrix());
            stmt.setInt(3, product.getStockRestant());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
            }

            return product;
        }
    }

    // ================= FIND BY NAME =================
    public Optional<Product> findByName(String nom) {
        String sql = "SELECT * FROM products WHERE nom = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nom);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int stock = Math.max(0, rs.getInt("stock_restant"));

                    Product product = new Product(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getDouble("prix_vente"),
                            stock
                    );
                    return Optional.of(product);
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du produit", e);
        }
    }

    // ================= FIND BY ID =================
    public Optional<Product> findById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int stock = Math.max(0, rs.getInt("stock_restant"));

                    Product product = new Product(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getDouble("prix_vente"),
                            stock
                    );
                    return Optional.of(product);
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche du produit", e);
        }
    }

    // ================= FIND ALL =================
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY nom";
        List<Product> products = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int stock = Math.max(0, rs.getInt("stock_restant"));

                Product product = new Product(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getDouble("prix_vente"),
                        stock
                );
                products.add(product);
            }

            return products;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des produits", e);
        }
    }

    // ================= UPDATE =================
    public boolean update(Product updatedProduct) {
        if (updatedProduct == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }

        String sql = "UPDATE products SET nom = ?, prix_vente = ?, stock_restant = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, updatedProduct.getNom());
            stmt.setDouble(2, updatedProduct.getPrix());
            stmt.setInt(3, updatedProduct.getStockRestant());
            stmt.setInt(4, updatedProduct.getId()); // ✅ CORRIGÉ

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du produit", e);
        }
    }

    // ✅ Version avec connexion fournie (pour transactions)
    public boolean update(Product updatedProduct, Connection conn) throws SQLException {
        if (updatedProduct == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }

        String sql = "UPDATE products SET nom = ?, prix_vente = ?, stock_restant = ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, updatedProduct.getNom());
            stmt.setDouble(2, updatedProduct.getPrix());
            stmt.setInt(3, updatedProduct.getStockRestant());
            stmt.setInt(4, updatedProduct.getId());

            return stmt.executeUpdate() > 0;
        }
    }

    // ================= UPDATE STOCK =================
    // ✅ Méthode dédiée pour mettre à jour uniquement le stock
    public boolean updateStock(int productId, int nouvelleQuantite) {
        String sql = "UPDATE products SET stock_restant = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, nouvelleQuantite);
            stmt.setInt(2, productId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du stock", e);
        }
    }

    // ✅ Version avec connexion fournie
    public boolean updateStock(int productId, int nouvelleQuantite, Connection conn) throws SQLException {
        String sql = "UPDATE products SET stock_restant = ? WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, nouvelleQuantite);
            stmt.setInt(2, productId);

            return stmt.executeUpdate() > 0;
        }
    }

    // ✅ Décrémenter le stock (pour les ventes)
    public boolean decrementStock(int productId, int quantite) {
        String sql = "UPDATE products SET stock_restant = stock_restant - ? WHERE id = ? AND stock_restant >= ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantite);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantite);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new IllegalStateException("Stock insuffisant ou produit introuvable");
            }

            return true;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la décrémentation du stock", e);
        }
    }

    // ✅ Version avec connexion fournie
    public boolean decrementStock(int productId, int quantite, Connection conn) throws SQLException {
        String sql = "UPDATE products SET stock_restant = stock_restant - ? WHERE id = ? AND stock_restant >= ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantite);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantite);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new IllegalStateException("Stock insuffisant ou produit introuvable");
            }

            return true;
        }
    }

    // ================= DELETE =================
    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du produit", e);
        }
    }

    // ================= LOW STOCK =================
    public List<Product> findLowStock(int seuil) {
        String sql = "SELECT * FROM products WHERE stock_restant < ? ORDER BY stock_restant";
        List<Product> products = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, seuil);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int stock = Math.max(0, rs.getInt("stock_restant"));

                    Product product = new Product(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getDouble("prix_vente"),
                            stock
                    );
                    products.add(product);
                }
            }

            return products;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des produits en stock faible", e);
        }
    }

    // ================= COUNT =================
    public int count() {
        String sql = "SELECT COUNT(*) FROM products";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            rs.next();
            return rs.getInt(1);

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du comptage des produits", e);
        }
    }

    // ================= EXISTS =================
    public boolean existsById(int id) {
        String sql = "SELECT 1 FROM products WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la vérification du produit", e);
        }
    }

    // ================= CONNECTION =================
    protected abstract Connection getConnection() throws SQLException;
}