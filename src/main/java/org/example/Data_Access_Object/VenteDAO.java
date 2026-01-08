package org.example.Data_Access_Object;

import org.example.model.Vente;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class VenteDAO {

    // ================= CREATE =================
    public Vente create(Vente vente) {
        if (vente == null) {
            throw new IllegalArgumentException("La vente ne peut pas être null");
        }

        // ✅ IMPORTANT : Inclure produit_id dans l'insertion
        String sql = "INSERT INTO ventes (produit_id, nom_produit, quantite, prix_unitaire, montant_total, date_vente) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, vente.getProduitId());        // ✅ ID du produit
            stmt.setString(2, vente.getNomProduit());
            stmt.setInt(3, vente.getQuantite());
            stmt.setDouble(4, vente.getPrixUnitaire());
            stmt.setDouble(5, vente.getMontantTotal());
            stmt.setTimestamp(6, Timestamp.valueOf(vente.getDateVente()));

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    vente.setId(rs.getInt(1));
                }
            }

            return vente;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de la vente: " + e.getMessage(), e);
        }
    }

    // ✅ Version avec connexion fournie (pour transactions)
    public Vente create(Vente vente, Connection conn) throws SQLException {
        if (vente == null) {
            throw new IllegalArgumentException("La vente ne peut pas être null");
        }

        String sql = "INSERT INTO ventes (produit_id, nom_produit, quantite, prix_unitaire, montant_total, date_vente) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, vente.getProduitId());
            stmt.setString(2, vente.getNomProduit());
            stmt.setInt(3, vente.getQuantite());
            stmt.setDouble(4, vente.getPrixUnitaire());
            stmt.setDouble(5, vente.getMontantTotal());
            stmt.setTimestamp(6, Timestamp.valueOf(vente.getDateVente()));

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    vente.setId(rs.getInt(1));
                }
            }

            return vente;
        }
    }

    // ================= FIND ALL =================
    public List<Vente> findAll() {
        String sql = "SELECT * FROM ventes ORDER BY date_vente DESC";
        List<Vente> ventes = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Vente vente = new Vente(
                        rs.getInt("id"),
                        rs.getInt("produit_id"),        // ✅ Récupérer produit_id
                        rs.getString("nom_produit"),
                        rs.getInt("quantite"),
                        rs.getDouble("prix_unitaire"),
                        rs.getDouble("montant_total"),
                        rs.getTimestamp("date_vente").toLocalDateTime()
                );
                ventes.add(vente);
            }

            return ventes;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ventes", e);
        }
    }

    // ================= FIND BY PRODUCT =================
    public List<Vente> findByProductId(int produitId) {
        String sql = "SELECT * FROM ventes WHERE produit_id = ? ORDER BY date_vente DESC";
        List<Vente> ventes = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, produitId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vente vente = new Vente(
                            rs.getInt("id"),
                            rs.getInt("produit_id"),
                            rs.getString("nom_produit"),
                            rs.getInt("quantite"),
                            rs.getDouble("prix_unitaire"),
                            rs.getDouble("montant_total"),
                            rs.getTimestamp("date_vente").toLocalDateTime()
                    );
                    ventes.add(vente);
                }
            }

            return ventes;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ventes du produit", e);
        }
    }

    // ================= FIND BY DATE RANGE =================
    public List<Vente> findByDateRange(LocalDateTime debut, LocalDateTime fin) {
        String sql = "SELECT * FROM ventes WHERE date_vente BETWEEN ? AND ? ORDER BY date_vente DESC";
        List<Vente> ventes = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(debut));
            stmt.setTimestamp(2, Timestamp.valueOf(fin));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vente vente = new Vente(
                            rs.getInt("id"),
                            rs.getInt("produit_id"),
                            rs.getString("nom_produit"),
                            rs.getInt("quantite"),
                            rs.getDouble("prix_unitaire"),
                            rs.getDouble("montant_total"),
                            rs.getTimestamp("date_vente").toLocalDateTime()
                    );
                    ventes.add(vente);
                }
            }

            return ventes;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ventes par période", e);
        }
    }

    // ================= GET TOTAL SALES =================
    public double getTotalSales() {
        String sql = "SELECT SUM(montant_total) as total FROM ventes";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
            return 0.0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du calcul du total des ventes", e);
        }
    }

    // ================= DELETE =================
    public boolean delete(int id) {
        String sql = "DELETE FROM ventes WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de la vente", e);
        }
    }

    // ================= COUNT =================
    public int count() {
        String sql = "SELECT COUNT(*) FROM ventes";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du comptage des ventes", e);
        }
    }

    // ================= CONNECTION =================
    protected abstract Connection getConnection() throws SQLException;
}