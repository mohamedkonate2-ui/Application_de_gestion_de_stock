package org.example.model;

import java.time.LocalDateTime;

public class Vente {

    private int id;
    private int produitId;  // ✅ ID du produit (clé étrangère)
    private final String nomProduit;
    private final int quantite;
    private final double prixUnitaire;
    private final double montantTotal;
    private final LocalDateTime dateVente;

    // 🔹 Constructeur principal (création d'une nouvelle vente)
    public Vente(int produitId, String nomProduit, int quantite, double prixUnitaire) {
        if (nomProduit == null || nomProduit.trim().isEmpty())
            throw new IllegalArgumentException("Nom produit invalide");
        if (quantite <= 0)
            throw new IllegalArgumentException("Quantité invalide");
        if (prixUnitaire < 0)
            throw new IllegalArgumentException("Prix invalide");
        if (produitId <= 0)
            throw new IllegalArgumentException("ID produit invalide");

        this.produitId = produitId;
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = quantite * prixUnitaire;
        this.dateVente = LocalDateTime.now();
    }

    // 🔹 Constructeur DB (reconstruction depuis la base de données)
    public Vente(int id, int produitId, String nomProduit, int quantite,
                 double prixUnitaire, double montantTotal,
                 LocalDateTime dateVente) {

        if (nomProduit == null || nomProduit.trim().isEmpty())
            throw new IllegalArgumentException("Nom produit invalide");
        if (quantite <= 0)
            throw new IllegalArgumentException("Quantité invalide");
        if (prixUnitaire < 0)
            throw new IllegalArgumentException("Prix invalide");
        if (dateVente == null)
            throw new IllegalArgumentException("Date invalide");

        this.id = id;
        this.produitId = produitId;
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montantTotal = montantTotal;
        this.dateVente = dateVente;
    }

    // ================= GETTERS =================
    public int getId() { return id; }
    public int getProduitId() { return produitId; }
    public String getNomProduit() { return nomProduit; }
    public int getQuantite() { return quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public double getMontantTotal() { return montantTotal; }
    public LocalDateTime getDateVente() { return dateVente; }

    // ================= SETTER =================
    public void setId(int id) { this.id = id; }

    @Override
    public String toString() {
        return String.format(
                "Vente #%d | Produit #%d (%s) | %d × %.2f = %.2f | %s",
                id, produitId, nomProduit, quantite, prixUnitaire, montantTotal, dateVente
        );
    }
}