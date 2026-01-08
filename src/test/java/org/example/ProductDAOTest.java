package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.example.Data_Access_Object.ProductDAO;
import org.example.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductDAOTest {

    private ProductDAO productDAO;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        productDAO = new ProductDAO() {
            @Override
            protected Connection getConnection() throws SQLException {
                return null;
            }
        };
        product1 = new Product("Sucre", 50, 10);
        product2 = new Product("Riz", 100, 20);
    }

    @Test
    void testCreate() {
        Product created = productDAO.create(product1);
        assertNotNull(created);
        assertEquals(1, productDAO.count());
    }

    @Test
    void testFindByName() {
        productDAO.create(product1);
        Optional<Product> found = productDAO.findByName("Sucre");
        assertTrue(found.isPresent());
        assertEquals("Sucre", found.get().getNom());
    }

    @Test
    void testFindAll() {
        productDAO.create(product1);
        productDAO.create(product2);
        List<Product> all = productDAO.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void testDelete() {
        productDAO.create(product1);
        boolean deleted = productDAO.delete("Sucre");
        assertTrue(deleted);
        assertEquals(0, productDAO.count());
    }

    @Test
    void testFindLowStock() {
        productDAO.create(product1); // stock = 40
        productDAO.create(product2); // stock = 80

        product1.vendre(35); // stock devient 5

        List<Product> lowStock = productDAO.findLowStock(10);
        assertEquals(1, lowStock.size());
        assertEquals("Sucre", lowStock.get(0).getNom());
    }

    @Test
    void testExists() {
        productDAO.create(product1);
        assertTrue(productDAO.exists("Sucre"));
        assertFalse(productDAO.exists("Farine"));
    }
}