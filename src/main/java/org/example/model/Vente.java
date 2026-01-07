package org.example.model;

import java.time.LocalDateTime;

public class Vente {
    private int id;
    private final Product product;
    private final String nomProduit;
    private final int quantite;
    private final double prixUnitaire;
    private final double montantTotal;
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
        this.nomProduit = product.getNom();
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = quantite * prixUnitaire;
        this.dateVente = LocalDateTime.now();

        // Mettre à jour le stock du produit
        product.vendre(quantite);
    }

    // Constructeur simplifié pour les tests (SANS prix et SANS id)
    public Vente(Product product, int quantite) {
        this(0, product, quantite, product != null ? product.getQuantiteSortie() : 0.0);
    }

    // ✅ Constructeur avec String (pour VenteDAO - lecture depuis la BD)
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
        this.product = null; // Pas d'objet Product complet
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = quantite * prixUnitaire;
        this.dateVente = LocalDateTime.now();
    }

    // ✅ Constructeur avec montant total et date (pour lire depuis la BD)
    public Vente(int id, String nomProduit, int quantite, double prixUnitaire, double montantTotal, LocalDateTime dateVente) {
        // ⚠️ Permettre un nom vide pour les produits supprimés
        if (nomProduit == null) {
            nomProduit = "[Produit inconnu]";
        }
        if (nomProduit.trim().isEmpty()) {
            nomProduit = "[Produit supprimé]";
        }
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }
        if (prixUnitaire < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif");
        }
        if (montantTotal < 0) {
            throw new IllegalArgumentException("Le montant total ne peut pas être négatif");
        }
        if (dateVente == null) {
            throw new IllegalArgumentException("La date de vente ne peut pas être null");
        }

        this.id = id;
        this.product = null;
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = montantTotal;
        this.dateVente = dateVente;
    }

    // Getters
    public int getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getNomProduit() {
        return nomProduit != null ? nomProduit :
                (product != null ? product.getNom() : "Produit inconnu");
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

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setDateVente(LocalDateTime dateVente) {
        this.dateVente = dateVente;
    }

    @Override
    public String toString() {
        return String.format("Vente #%d - %s: %d unité(s) × %.2f = %.2f",
                id, getNomProduit(), quantite, prixUnitaire, montantTotal);
    }
}