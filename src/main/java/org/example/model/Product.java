package org.example.model;

public class Product {
    private String nom;
    private int quantiteEntree;
    private int quantiteSortie;

    public Product(String nom, int quantiteEntree, int quantiteSortie) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du produit ne peut pas être vide");
        }
        if (quantiteEntree < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        }
        if (quantiteSortie < 0) {
            throw new IllegalArgumentException("La quantité sortie ne peut pas être négative");
        }

        this.nom = nom;
        this.quantiteEntree = quantiteEntree;
        this.quantiteSortie = quantiteSortie;
    }

    public Product(String nom, int quantiteEntree) {
        this(nom, quantiteEntree, 0);
    }

    public int getStockRestant() {
        return quantiteEntree - quantiteSortie;
    }

    public void vendre(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité à vendre doit être positive");
        }
        if (getStockRestant() < quantite) {
            throw new IllegalArgumentException("Stock insuffisant pour cette vente");
        }
        this.quantiteSortie += quantite;
    }

    public String getNom() {
        return nom;
    }

    public int getQuantiteEntree() {
        return quantiteEntree;
    }

    public int getQuantiteSortie() {
        return quantiteSortie;
    }
}