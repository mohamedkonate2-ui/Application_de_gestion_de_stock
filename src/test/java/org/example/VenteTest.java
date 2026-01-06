package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.example.model.Product;
import org.example.model.Vente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class VenteTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product("Riz", 20, 5 );
    }

    // ✅ Test 1 : création vente valide
    @Test
    void testCreationVente() {
        Vente vente = new Vente(product, 5);
        assertNotNull(vente);
    }

    // ✅ Test 2 : vente met à jour le stock
    @Test
    void testVenteMetAJourStock() {
        int stockAvant = product.getStockRestant();
        new Vente(product, 5);
        assertEquals(stockAvant - 5, product.getStockRestant());
    }

    // ❌ Test 3 : vente impossible si stock insuffisant
    @Test
    void testVenteImpossibleStockInsuffisant() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vente(product, 100);
        });
    }

    // ❌ Test 4 : quantité invalide
    @Test
    void testQuantiteInvalide() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Vente(product, 0);
        });
    }
}
