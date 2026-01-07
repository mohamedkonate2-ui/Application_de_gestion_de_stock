package org.example.Data_Access_Object;

import org.example.model.Product;
import org.example.model.Vente;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class VenteDAO {

    /**
     * Crée une nouvelle vente avec un objet Product complet
     * Le trigger MySQL mettra automatiquement à jour le stock
     */
    public Vente create(Vente vente) {
        if (vente == null) {
            throw new IllegalArgumentException("La vente ne peut pas être null");
        }

        // Vérifier si on a un Product ou juste un nom
        Product product = vente.getProduct();
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null pour créer une vente");
        }

        String sql = "INSERT INTO ventes (produit_id, quantite, prix_unitaire, montant_total, date_vente) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, product.getId());
            stmt.setInt(2, vente.getQuantite());
            stmt.setDouble(3, vente.getPrixUnitaire());
            stmt.setDouble(4, vente.getMontantTotal());
            stmt.setTimestamp(5, Timestamp.valueOf(vente.getDateVente()));

            stmt.executeUpdate();

            // Récupérer l'ID généré
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                vente.setId(rs.getInt(1));
            }

            return vente;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de la vente: " + e.getMessage(), e);
        }
    }

    /**
     * Trouve une vente par son ID
     */
    public Optional<Vente> findById(int id) {
        String sql = "SELECT v.*, p.nom AS nom_produit " +
                "FROM ventes v " +
                "JOIN products p ON v.produit_id = p.id " +
                "WHERE v.id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Vente vente = mapResultSetToVente(rs);
                return Optional.of(vente);
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche de la vente", e);
        }
    }

    /**
     * Récupère toutes les ventes avec JOIN pour avoir le nom du produit
     */
    public List<Vente> findAll() {
        // ✅ Utiliser LEFT JOIN pour inclure les ventes même si le produit a été supprimé
        String sqlWithId = "SELECT v.*, p.nom AS nom_produit " +
                "FROM ventes v " +
                "LEFT JOIN products p ON v.produit_id = p.id " +
                "ORDER BY v.date_vente DESC";

        // Fallback : ancienne structure avec nom_produit directement
        String sqlWithName = "SELECT * FROM ventes ORDER BY date_vente DESC";

        List<Vente> ventes = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = null;
            try {
                // Essayer d'abord avec la nouvelle structure (produit_id)
                rs = stmt.executeQuery(sqlWithId);
            } catch (SQLException e) {
                // Si ça échoue, essayer avec l'ancienne structure
                System.err.println("⚠️ La colonne produit_id n'existe pas encore. Utilisation de nom_produit.");
                rs = stmt.executeQuery(sqlWithName);
            }

            while (rs.next()) {
                try {
                    Vente vente = mapResultSetToVente(rs);
                    ventes.add(vente);
                } catch (SQLException e) {
                    // Ignorer les ventes invalides et continuer
                    System.err.println("⚠️ Vente ignorée: " + e.getMessage());
                }
            }

            return ventes;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ventes: " + e.getMessage(), e);
        }
    }

    /**
     * Récupère les ventes d'un produit spécifique
     */
    public List<Vente> findByProductId(int produitId) {
        String sql = "SELECT v.*, p.nom AS nom_produit " +
                "FROM ventes v " +
                "JOIN products p ON v.produit_id = p.id " +
                "WHERE v.produit_id = ? " +
                "ORDER BY v.date_vente DESC";
        List<Vente> ventes = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, produitId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vente vente = mapResultSetToVente(rs);
                ventes.add(vente);
            }

            return ventes;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ventes du produit", e);
        }
    }

    /**
     * Récupère les ventes par période
     */
    public List<Vente> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = "SELECT v.*, p.nom AS nom_produit " +
                "FROM ventes v " +
                "JOIN products p ON v.produit_id = p.id " +
                "WHERE v.date_vente BETWEEN ? AND ? " +
                "ORDER BY v.date_vente DESC";
        List<Vente> ventes = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, Timestamp.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vente vente = mapResultSetToVente(rs);
                ventes.add(vente);
            }

            return ventes;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ventes par période", e);
        }
    }

    /**
     * Supprime une vente (le trigger restaurera automatiquement le stock)
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM ventes WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de la vente", e);
        }
    }

    /**
     * Calcule le total des ventes
     */
    public double calculateTotalSales() {
        String sql = "SELECT COALESCE(SUM(montant_total), 0) AS total FROM ventes";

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

    /**
     * Compte le nombre total de ventes
     */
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

    /**
     * Convertit un ResultSet en objet Vente
     * Utilise le constructeur avec String (sans objet Product complet)
     */
    private Vente mapResultSetToVente(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");

        // ✅ Essayer différents noms de colonnes possibles
        String nomProduit = null;
        try {
            nomProduit = rs.getString("nom_produit");
        } catch (SQLException e) {
            // Si nom_produit n'existe pas, essayer "nom"
            try {
                nomProduit = rs.getString("nom");
            } catch (SQLException e2) {
                // Dernière tentative avec le nom de la colonne p.nom du JOIN
                System.err.println("⚠️ Colonnes disponibles dans le ResultSet:");
                ResultSetMetaData metaData = rs.getMetaData();
                for (int i = 1; i <= metaData.getColumnCount(); i++) {
                    System.err.println("  - " + metaData.getColumnName(i) + " = " + rs.getString(i));
                }
            }
        }

        // ⚠️ Si le nom est null ou vide, utiliser un nom par défaut
        if (nomProduit == null || nomProduit.trim().isEmpty()) {
            System.err.println("⚠️ ATTENTION: La vente ID " + id + " a un produit sans nom. Produit probablement supprimé.");
            nomProduit = "[Produit supprimé ou inconnu]";
        }

        int quantite = rs.getInt("quantite");
        double prixUnitaire = rs.getDouble("prix_unitaire");
        double montantTotal = rs.getDouble("montant_total");
        LocalDateTime dateVente = rs.getTimestamp("date_vente").toLocalDateTime();

        // Utiliser le constructeur complet avec tous les paramètres
        Vente vente = new Vente(id, nomProduit, quantite, prixUnitaire, montantTotal, dateVente);

        return vente;
    }

    /**
     * Méthode abstraite à implémenter par les sous-classes
     */
    protected abstract Connection getConnection() throws SQLException;
}