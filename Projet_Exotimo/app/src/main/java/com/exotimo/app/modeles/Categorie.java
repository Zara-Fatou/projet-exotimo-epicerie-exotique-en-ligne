package com.exotimo.app.modeles;

// Représente une catégorie de produits
public class Categorie {
    private int id;
    private String nom;

    public Categorie(int id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    // Pour l'affichage dans les spinners/listes
    @Override
    public String toString() {
        return nom;
    }
}
