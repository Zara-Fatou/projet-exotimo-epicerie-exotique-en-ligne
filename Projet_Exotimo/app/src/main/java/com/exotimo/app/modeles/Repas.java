package com.exotimo.app.modeles;

public class Repas extends Produit {

    private final int tempsPreparationMinutes;

    public Repas(int id, String nom, double prixBase, int imageResId, int tempsPreparationMinutes) {
        this(id, nom, prixBase, imageResId, tempsPreparationMinutes, "");
    }

    public Repas(int id, String nom, double prixBase, int imageResId, int tempsPreparationMinutes, String description) {
        super(id, nom, prixBase, imageResId, Produit.CATEGORIE_REPAS, description);
        this.tempsPreparationMinutes = tempsPreparationMinutes;
    }

    public int getTempsPreparationMinutes() {
        return tempsPreparationMinutes;
    }

    // getPrixParTaille("Petit"/"Moyen"/"Grand") est déjà géré par Produit
    // (même logique pour tous les repas) : pas besoin de le redéfinir ici.

    @Override
    public String afficherDetails() {
        return super.afficherDetails() + " (Temps de préparation : Prêt en " + tempsPreparationMinutes + " min)";
    }
}
