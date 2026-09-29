package com.exotimo.app.modeles;

public class Repas extends Produit{

    private final int tempsPreparationMinutes;
    private String taille = "Moyen";

    
    public Repas(int id, String nom, double prixBase, int imageResId, int tempsPreparationMinutes) {
        super(id, nom, prixBase, imageResId, Produit.CATEGORIE_REPAS);
        this.tempsPreparationMinutes = tempsPreparationMinutes;
    }

    public String getTaille(){
        return taille;
    }

    public int getTempsPreparationMinutes() {
        return tempsPreparationMinutes;
    }

  


    @ Override
    public double getPrixParTaille(String taille){
        switch (taille){
            case "Petit":
                return getPrixBase() * 0.8;
            case "Moyen":
                return getPrixBase();
            case "Grand":
                return getPrixBase() * 1.2;
            default:
                return getPrixBase();
        }
    }

  @Override
    public String afficherDetails() {
        return super.afficherDetails() + " (Temps de préparation : Prêt en " +tempsPreparationMinutes + " min)";
    }


}
