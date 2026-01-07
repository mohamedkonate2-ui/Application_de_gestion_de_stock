package org.example.model;

public class Product {
    private int id;  // ✅ ID du produit dans la base de données
    private String nom;
    private double quantiteEntree;  // ou prix_vente selon votre logique
    private double quantiteSortie;
    private int stockRestant;

    // Constructeur principal
    public Product(String nom, double quantiteEntree, int stockRestant) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du produit ne peut pas être vide");
        }
        if (quantiteEntree < 0) {
            throw new IllegalArgumentException("La quantité d'entrée ne peut pas être négative");
        }
        if (stockRestant < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif");
        }

        this.nom = nom;
        this.quantiteEntree = quantiteEntree;
        this.stockRestant = stockRestant;
        this.quantiteSortie = 0;
    }

    // Constructeur avec ID
    public Product(int id, String nom, double quantiteEntree, int stockRestant) {
        this(nom, quantiteEntree, stockRestant);
        this.id = id;
    }

    // Méthode pour enregistrer une vente
    public void vendre(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité à vendre doit être positive");
        }
        if (quantite > stockRestant) {
            throw new IllegalArgumentException("Stock insuffisant pour cette vente");
        }

        this.stockRestant -= quantite;
        this.quantiteSortie += quantite;
    }

    // Méthode pour ajouter du stock
    public void ajouterStock(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité à ajouter doit être positive");
        }
        this.stockRestant += quantite;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getQuantiteEntree() {
        return quantiteEntree;
    }

    public double getQuantiteSortie() {
        return quantiteSortie;
    }

    public int getStockRestant() {
        return stockRestant;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du produit ne peut pas être vide");
        }
        this.nom = nom;
    }

    public void setQuantiteEntree(double quantiteEntree) {
        if (quantiteEntree < 0) {
            throw new IllegalArgumentException("La quantité d'entrée ne peut pas être négative");
        }
        this.quantiteEntree = quantiteEntree;
    }

    public void setQuantiteSortie(double quantiteSortie) {
        if (quantiteSortie < 0) {
            throw new IllegalArgumentException("La quantité de sortie ne peut pas être négative");
        }
        this.quantiteSortie = quantiteSortie;
    }

    public void setStockRestant(int stockRestant) {
        if (stockRestant < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif");
        }
        this.stockRestant = stockRestant;
    }

    @Override
    public String toString() {
        return String.format("Product{id=%d, nom='%s', quantiteEntree=%.2f, stockRestant=%d}",
                id, nom, quantiteEntree, stockRestant);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Product product = (Product) obj;
        return id == product.id && nom.equals(product.nom);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, nom);
    }
}