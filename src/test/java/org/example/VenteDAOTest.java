package org.example;

import org.example.Data_Access_Object.VenteDAO;
import org.example.model.Vente;
import org.junit.jupiter.api.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration pour VenteDAO avec base H2 en mémoire
 */
public class VenteDAOTest {

    private static Connection connection;
    private VenteDAO venteDAO;

    @BeforeAll
    static void setupDatabase() throws Exception {
        // Base H2 en mémoire (remplace MySQL pour les tests)
        connection = DriverManager.getConnection(
                "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
                "sa",
                ""
        );

        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE ventes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nom_produit VARCHAR(255),
                    quantite INT,
                    prix_unitaire DOUBLE,
                    montant_total DOUBLE,
                    date_vente TIMESTAMP
                )
            """);
        }
    }

    @AfterAll
    static void closeDatabase() throws Exception {
        connection.close();
    }

    @BeforeEach
    void setup() {
        // DAO surchargé pour utiliser la connexion H2
        venteDAO = new VenteDAO() {
            @Override
            protected Connection getConnection() {
                return connection;
            }
        };
    }

    @Test
    void testCreateVente() {
        Vente vente = new Vente(0, "Clavier", 2, 50.0,20, LocalDateTime.now());

        Vente saved = venteDAO.create(vente);

        assertTrue(saved.getId() > 0);
        assertEquals(100.0, saved.getMontantTotal());
    }

    @Test
    void testFindById() {
        Vente vente = new Vente(0, "Souris", 3, 20.0);
        Vente saved = venteDAO.create(vente);

        Optional<Vente> found = venteDAO.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Produit inconnu", found.get().getNomProduit());
        assertEquals(60.0, found.get().getMontantTotal());
    }

    @Test
    void testFindByIdNotFound() {
        Optional<Vente> found = venteDAO.findById(999);
        assertFalse(found.isPresent());
    }
}
