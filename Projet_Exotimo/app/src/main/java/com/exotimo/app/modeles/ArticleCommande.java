package com.exotimo.app.modeles;

public class ArticleCommande {

    private final Produit produit;
    private int quantite;
    private final String taille; // "Petit", "Moyen", "Grand" - utile seulement pour un Repas

    public ArticleCommande(Produit produit, int quantite, String taille) {
        this.produit = produit;
        this.quantite = quantite;
        this.taille = taille;
    }

    public Produit getProduit() {
        return produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public String getTaille() {
        return taille;
    }


    public double getSousTotal() {
        return produit.getPrixParTaille(taille) * quantite;
    }

    public String afficherDetails() {
        return quantite + " x " + produit.afficherDetails();
    }
}