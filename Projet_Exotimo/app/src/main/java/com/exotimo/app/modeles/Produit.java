package com.exotimo.app.modeles;

import java.util.Locale;

public class Produit {

    public static final String CATEGORIE_REPAS = "Repas";
    public static final String CATEGORIE_EPICERIE = "Epicerie";

    private final int id;
    private final String nom;
    private final double prixBase;
    private final int imageResId;
    private final String categorie;
    private final String description;

    public Produit(int id, String nom, double prixBase, int imageResId, String categorie) {
        this(id, nom, prixBase, imageResId, categorie, "");
    }

    public Produit(int id, String nom, double prixBase, int imageResId, String categorie, String description) {
        this.id = id;
        this.nom = nom;
        this.prixBase = prixBase;
        this.imageResId = imageResId;
        this.categorie = categorie;
        this.description = description != null ? description : "";
    }



    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getPrixBase() {
        return prixBase;
    }

    public int getImageResId() {
        return imageResId;
    }

    public String getCategorie() {
        return categorie;
    }

    public String getDescription() {
        return description;
    }
    public boolean estRepas() {
        return CATEGORIE_REPAS.equals(categorie);
    }

    public boolean estEpicerie() {
        return CATEGORIE_EPICERIE.equals(categorie);

    }

    public  double getPrixParTaille(String taille){
        if (!estRepas() || taille == null) return prixBase;

        switch (taille){
            case "Petit":
                return prixBase * 0.8;
            case "Moyen":
                return prixBase * 1.0;
            case "Grand":
                return prixBase * 1.2;
            default:
                return prixBase;
        }
    }

    /*
    Afficher les details du produit
     */
    public String afficherDetails() {
        return nom + " - " + String.format(Locale.CANADA, "%.2f $", prixBase);
    }



}
