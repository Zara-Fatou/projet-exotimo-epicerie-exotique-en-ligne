package com.exotimo.app.modeles;

public class Epicerie extends Produit{


private final String unite;
    public Epicerie(int id, String nom, double prixBase, int imageResId, String unite) {
        super(id, nom, prixBase, imageResId,Produit.CATEGORIE_EPICERIE);
        this.unite = unite;
    }


    // Getters et setters
    public String getUnite() {
        return unite;
    }

    @Override
    public String afficherDetails() {
        return super.afficherDetails() + " (" + unite + ")";
    }

}
