package com.exotimo.app.modeles;

public class Epicerie extends Produit{



    public Epicerie(int id, String nom, double prixBase, int imageResId) {
        super(id, nom, prixBase, imageResId,Produit.CATEGORIE_EPICERIE);
    }


    // Getters et setters

}
