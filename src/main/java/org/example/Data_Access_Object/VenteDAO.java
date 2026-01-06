package org.example.Data_Access_Object;

import org.example.model.Vente;
import java.sql.*;

import java.util.Optional;

public class VenteDAO {

    private String url = "jdbc:mysql://localhost:3306/inventory_db";
    private String username = "root";
    private String password = "password";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public Vente create(Vente vente) {
        String sql = "INSERT INTO ventes (nom_produit, quantite, prix_unitaire, montant_total, date_vente) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, vente.getNomProduit());
            stmt.setInt(2, vente.getQuantite());
            stmt.setDouble(3, vente.getPrixUnitaire());
            stmt.setDouble(4, vente.getMontantTotal());
            stmt.setTimestamp(5, Timestamp.valueOf(vente.getDateVente()));

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                vente.setId(rs.getInt(1));
            }

            return vente;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de la vente", e);
        }
    }

    public Optional<Vente> findById(int id) {
        String sql = "SELECT * FROM ventes WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Vente vente = new Vente(
                        rs.getInt("id"),
                        rs.getString("nom_produit"),
                        rs.getInt("quantite"),
                        rs.getDouble("prix_unitaire")
                );
                return Optional.of(vente);
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche de la vente", e);
        }
    }

    // Autres méthodes CRUD...
}