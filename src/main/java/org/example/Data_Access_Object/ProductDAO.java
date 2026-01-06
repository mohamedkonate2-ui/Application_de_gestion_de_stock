package org.example.Data_Access_Object;

import org.example.model.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDAO {

    // Simulation d'une base de données en mémoire
    private List<Product> products;
    private int nextId;

    public ProductDAO() {
        this.products = new ArrayList<>();
        this.nextId = 1;
    }

    // CREATE - Ajouter un produit
    public Product create(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }
        products.add(product);
        return product;
    }

    // READ - Récupérer un produit par son nom
    public Optional<Product> findByName(String nom) {
        return products.stream()
                .filter(p -> p.getNom().equalsIgnoreCase(nom))
                .findFirst();
    }

    // READ - Récupérer tous les produits
    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    // UPDATE - Mettre à jour un produit
    public boolean update(String nom, Product updatedProduct) {
        Optional<Product> existingProduct = findByName(nom);
        if (existingProduct.isPresent()) {
            int index = products.indexOf(existingProduct.get());
            products.set(index, updatedProduct);
            return true;
        }
        return false;
    }

    // DELETE - Supprimer un produit
    public boolean delete(String nom) {
        return products.removeIf(p -> p.getNom().equalsIgnoreCase(nom));
    }

    // Récupérer les produits avec stock faible (< seuil)
    public List<Product> findLowStock(int seuil) {
        return products.stream()
                .filter(p -> p.getStockRestant() < seuil)
                .toList();
    }

    // Compter le nombre total de produits
    public int count() {
        return products.size();
    }

    // Vérifier si un produit existe
    public boolean exists(String nom) {
        return findByName(nom).isPresent();
    }
}