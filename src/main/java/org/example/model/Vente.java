package org.example.model;

import java.time.LocalDateTime;

public class Vente {
    private int id;
    private Product product;
    private int quantite;
    private double prixUnitaire;
    private double montantTotal;
    private LocalDateTime dateVente;

    // Constructeur complet avec Product
    public Vente(int id, Product product, int quantite, double prixUnitaire) {
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }
        if (prixUnitaire < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif");
        }

        // Vérifier le stock disponible
        if (product.getStockRestant() < quantite) {
            throw new IllegalArgumentException("Stock insuffisant pour cette vente");
        }

        this.id = id;
        this.product = product;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = quantite * prixUnitaire;
        this.dateVente = LocalDateTime.now();

        // Mettre à jour le stock du produit
        product.vendre(quantite);
    }

    // ✅ Constructeur simplifié pour les tests (SANS prix et SANS id)
    public Vente(Product product, int quantite) {
        this(0, product, quantite, 0.0);
    }

    // ✅ Constructeur avec String (SANS chaînage this())
    public Vente(int id, String nomProduit, int quantite, double prixUnitaire) {
        if (nomProduit == null || nomProduit.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du produit ne peut pas être vide");
        }
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }
        if (prixUnitaire < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif");
        }

        this.id = id;
        this.product = null; // Pas d'objet Product
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = quantite * prixUnitaire;
        this.dateVente = LocalDateTime.now();
        // ⚠️ Pas d'appel à product.vendre() car product est null
    }

    // Getters
    public int getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getNomProduit() {
        // ✅ Gérer le cas où product est null
        return product != null ? product.getNom() : "Produit inconnu";
    }

    public int getQuantite() {
        return quantite;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public double getMontantTotal() {
        return montantTotal;
    }

    public LocalDateTime getDateVente() {
        return dateVente;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        String nomProduit = product != null ? product.getNom() : "Produit inconnu";
        return String.format("Vente #%d - %s: %d unité(s) × %.2f€ = %.2f€",
                id, nomProduit, quantite, prixUnitaire, montantTotal);
    }
}