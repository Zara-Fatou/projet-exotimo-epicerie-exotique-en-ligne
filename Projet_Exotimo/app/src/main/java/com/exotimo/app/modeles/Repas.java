package com.exotimo.app.modeles;

public class Repas extends Produit{


    public Repas(int id, String nom, double prixBase, int imageResId) {
        super(id, nom, prixBase, imageResId, Produit.CATEGORIE_REPAS);
    }
}
