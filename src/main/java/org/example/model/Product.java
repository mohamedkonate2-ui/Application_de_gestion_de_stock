package org.example.model;

public class Product {

    private int id; // utile pour la base de données
    private String nom;
    private int quantiteEntree;
    private int quantiteSortie;
    private double prixAchat;
    private double prixVente;

    // Constructeur complet (avec ID pour DAO)
    public Product(int id, String nom, int quantiteEntree, int quantiteSortie,
                   double prixAchat, double prixVente) {
        this(nom, quantiteEntree, quantiteSortie);
        this.id = id;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
    }

    // Constructeur sans ID (nouveau produit)
    public Product(String nom, int quantiteEntree, int quantiteSortie,
                   double prixAchat, double prixVente) {
        if (nom == null || nom.trim().isEmpty())
            throw new IllegalArgumentException("Le nom du produit ne peut pas être vide");
        if (quantiteEntree < 0)
            throw new IllegalArgumentException("La quantité entrée ne peut pas être négative");
        if (quantiteSortie < 0)
            throw new IllegalArgumentException("La quantité sortie ne peut pas être négative");
        if (prixAchat < 0 || prixVente < 0)
            throw new IllegalArgumentException("Les prix ne peuvent pas être négatifs");

        this.nom = nom;
        this.quantiteEntree = quantiteEntree;
        this.quantiteSortie = quantiteSortie;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
    }

    // Constructeur simplifié (quantité sortie = 0)
    public Product(String nom, int quantiteEntree) {
        this(nom, quantiteEntree, 0, 0, 0);
    }

    // ➕ Vendre un produit
    public void vendre(int quantite) {
        if (quantite <= 0)
            throw new IllegalArgumentException("La quantité à vendre doit être positive");
        if (getStockRestant() < quantite)
            throw new IllegalArgumentException("Stock insuffisant pour cette vente");
        this.quantiteSortie += quantite;
    }

    // 🔹 Calcul du stock restant
    public int getStockRestant() {
        return quantiteEntree - quantiteSortie;
    }

    // ➕ Ajouter du stock
    public void addStock(int quantite) {
        if (quantite <= 0)
            throw new IllegalArgumentException("La quantité ajoutée doit être positive");
        this.quantiteEntree += quantite;
    }

    // 🔹 Getters
    public int getId() { return id; }
    public String getNom() { return nom; }
    public int getQuantiteEntree() { return quantiteEntree; }
    public int getQuantiteSortie() { return quantiteSortie; }
    public double getPrixAchat() { return prixAchat; }
    public double getPrixVente() { return prixVente; }

    // 🔹 Setters (uniquement pour Swing/DAO)
    public void setNom(String nom) { this.nom = nom; }
    public void setQuantiteEntree(int q) { this.quantiteEntree = q; }
    public void setQuantiteSortie(int q) { this.quantiteSortie = q; }
    public void setPrixAchat(double prix) { this.prixAchat = prix; }
    public void setPrixVente(double prix) { this.prixVente = prix; }
}
