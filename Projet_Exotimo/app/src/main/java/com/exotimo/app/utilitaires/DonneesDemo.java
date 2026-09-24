package com.exotimo.app.utilitaires;

import com.exotimo.app.modeles.Epicerie;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.modeles.Repas;

import java.util.ArrayList;
import java.util.List;

public class DonneesDemo {

    public static List<Produit> creerCatalogueRestaurant() {
        List<Produit> plats = new ArrayList<>();
        plats.add(new Repas(1, "Ndolé au poulet", 18.99, android.R.drawable.ic_menu_gallery, 30));
        plats.add(new Repas(2, "Poulet DG", 19.99, android.R.drawable.ic_menu_gallery, 35));
        plats.add(new Repas(3, "Thiéboudienne", 17.99, android.R.drawable.ic_menu_gallery, 40));
        plats.add(new Repas(4, "Poulet Yassa", 16.99, android.R.drawable.ic_menu_gallery, 25));
        plats.add(new Repas(5, "Attiéké poisson braisé", 18.49, android.R.drawable.ic_menu_gallery, 30));
        plats.add(new Repas(6, "Poulet à la moambe", 19.49, android.R.drawable.ic_menu_gallery, 35));
        plats.add(new Repas(7, "Jollof Rice au poulet", 15.99, android.R.drawable.ic_menu_gallery, 25));
        plats.add(new Repas(8, "Injera, assortiment de viandes et légumes", 21.99, android.R.drawable.ic_menu_gallery, 20));
        plats.add(new Repas(9, "Pad Thaï aux crevettes", 16.49, android.R.drawable.ic_menu_gallery, 20));
        plats.add(new Repas(10, "Biryani au poulet", 17.49, android.R.drawable.ic_menu_gallery, 30));
        return plats;
    }

    public static List<Produit> creerCatalogueEpicerie() {
        List<Produit> produits = new ArrayList<>();
        produits.add(new Epicerie(11, "Mangue", 2.99, android.R.drawable.ic_menu_gallery, "kg"));
        produits.add(new Epicerie(12, "Plantain", 1.99, android.R.drawable.ic_menu_gallery, "kg"));
        produits.add(new Epicerie(13, "Gombo", 3.49, android.R.drawable.ic_menu_gallery, "kg"));
        produits.add(new Epicerie(14, "Manioc", 2.49, android.R.drawable.ic_menu_gallery, "kg"));
        produits.add(new Epicerie(15, "Gingembre frais", 4.99, android.R.drawable.ic_menu_gallery, "kg"));
        produits.add(new Epicerie(16, "Poivre de Penja", 6.99, android.R.drawable.ic_menu_gallery, "50g"));
        produits.add(new Epicerie(17, "Viande de bœuf fumée", 12.99, android.R.drawable.ic_menu_gallery, "kg"));
        produits.add(new Epicerie(18, "Poisson fumé", 10.99, android.R.drawable.ic_menu_gallery, "kg"));
        produits.add(new Epicerie(19, "Bar / Loup de mer", 14.99, android.R.drawable.ic_menu_gallery, "kg"));
        produits.add(new Epicerie(20, "Crabes congelés", 13.99, android.R.drawable.ic_menu_gallery, "kg"));
        return produits;
    }
}