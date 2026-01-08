package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.example.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        // Produit avec 50 en stock entré, 10 déjà sorti = 40 restant
        product = new Product("Sucre", 50, 10);
    }

    // ✅ Test 1 : calcul du stock restant
    @Test
    void testStockRestant() {
        assertEquals(40, product.getStockRestant(),
                "Le stock restant doit être quantité entrée - quantité sortie");
    }

    // ✅ Test 2 : vente valide
    @Test
    void testVenteValide() {
        product.vendre(5);
        assertEquals(35, product.getStockRestant());
    }

    // ❌ Test 3 : vente impossible si stock insuffisant
    @Test
    void testVenteImpossibleStockInsuffisant() {
        assertThrows(IllegalArgumentException.class, () -> {
            product.vendre(100);
        });
    }

    // ❌ Test 4 : nom produit vide interdit
    @Test
    void testNomProduitObligatoire() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Product("riz", 10 ,10);
        });
    }

    // ❌ Test 5 : quantité négative interdite
    @Test
    void testQuantiteNegativeInterdite() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Product("Riz", -5 ,3 );
        });
    }

    // ⚠️ Test 6 : alerte stock (< 10)
    @Test
    void testAlerteStock() {
        product.vendre(35); // stock = 5
        assertTrue(product.getStockRestant() < 10,
                "Une alerte doit être déclenchée si stock < 10");
    }
}
