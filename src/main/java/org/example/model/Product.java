package org.example.model;

public class Product {

    private int id;
    private String nom;
    private double prix;
    private int stockRestant;

    // 🔹 Création
    public Product(String nom, double prix, int stockRestant) {
        if (nom == null || nom.trim().isEmpty())
            throw new IllegalArgumentException("Nom invalide");
        if (prix <= 0)
            throw new IllegalArgumentException("Prix invalide");
        if (stockRestant < 0)
            throw new IllegalArgumentException("Stock invalide");

        this.nom = nom;
        this.prix = prix;
        this.stockRestant = stockRestant;
    }

    // 🔹 Chargement DB
    public Product(int id, String nom, double prix, int stockRestant) {
        this(nom, prix, stockRestant);
        this.id = id;
    }

    // ================= GETTERS =================
    public int getId() { return id; }
    public String getNom() { return nom; }
    public double getPrix() { return prix; }
    public int getStockRestant() { return stockRestant; }

    // ================= SETTERS =================
    public void setId(int id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrix(double prix) { this.prix = prix; }
    public void setStockRestant(int stockRestant) { this.stockRestant = stockRestant; }

    @Override
    public String toString() {
        return nom + " | Prix: " + prix + " | Stock: " + stockRestant;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Product && ((Product) o).id == this.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }



}
