package org.example.model;

public class Vente {

    private Product product;
    private int quantite;

    public Vente(Product product, int quantite) {

        if (product == null)
            throw new IllegalArgumentException("Produit obligatoire");

        if (quantite <= 0)
            throw new IllegalArgumentException("Quantité invalide");

        if (quantite > product.getStockRestant())
            throw new IllegalArgumentException("Stock insuffisant");

        this.product = product;
        this.quantite = quantite;

        // mise à jour du stock
        product.vendre(quantite);
    }
}
