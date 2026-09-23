package com.exotimo.app.modeles;

public class Repas extends Produit{

    private final int tempsPreparationMinutes;
    public Repas(int id, String nom, double prixBase, int imageResId, int tempsPreparationMinutes) {
        super(id, nom, prixBase, imageResId, Produit.CATEGORIE_REPAS);
        this.tempsPreparationMinutes = tempsPreparationMinutes;
    }

    public int getTempsPreparationMinutes() {
        return tempsPreparationMinutes;
    }

    @Override
    public String afficherDetails() {
        return super.afficherDetails() + " (Temps de préparation : Prêt en " +tempsPreparationMinutes + " min)";
    }


}
