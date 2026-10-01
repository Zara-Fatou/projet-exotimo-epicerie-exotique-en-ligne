package com.exotimo.app.utilitaires;

import com.exotimo.app.R;
import com.exotimo.app.modeles.Epicerie;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.modeles.Repas;

import java.util.ArrayList;
import java.util.List;

public class DonneesDemo {

    public static List<Produit> creerCatalogueRestaurant() {
        List<Produit> plats = new ArrayList<>();
        plats.add(new Repas(1, "Ndole", 18.99, R.drawable.ndole, 30));
        plats.add(new Repas(2, "Poulet DG", 19.99, R.drawable.pouletdg, 35));
        plats.add(new Repas(3, "Tigadeguena", 17.99, R.drawable.tiguadeg, 40));
        plats.add(new Repas(4, "Poulet Yassa", 16.99, R.drawable.pouletyassa, 25));
        plats.add(new Repas(5, "Sushi", 18.49, R.drawable.sushi, 30));
        plats.add(new Repas(6, "Poulet à la moambe", 19.49, R.drawable.moambe, 35));
        plats.add(new Repas(7, "Jollof Rice au poulet", 15.99, R.drawable.pouletyassa, 25));
        plats.add(new Repas(8, "Pad thai aux crevettes", 21.99, R.drawable.padthai, 20));
        plats.add(new Repas(9, "Poulet braisé", 16.49, R.drawable.pouletdg, 20));
        plats.add(new Repas(10, "Poisson braisé", 17.49, R.drawable.poissonbraise, 30));
        return plats;
    }

    public static List<Produit> creerCatalogueEpicerie() {
        List<Produit> produits = new ArrayList<>();
        produits.add(new Epicerie(11, "Mangue", 2.99, R.drawable.avocat, "kg"));
        produits.add(new Epicerie(12, "Plantain", 1.99, R.drawable.plantain, "kg"));
        produits.add(new Epicerie(13, "Feuilles de manioc", 3.49, R.drawable.feuillemanioc, "kg"));
        produits.add(new Epicerie(14, "Manioc", 2.49, R.drawable.feuillemanioc, "kg"));
        produits.add(new Epicerie(15, "Gingembre frais", 4.99, R.drawable.oignon, "kg"));
        produits.add(new Epicerie(16, "Avocat", 6.99, R.drawable.avocat, "50g"));
        produits.add(new Epicerie(17, "Viande de bœuf fumée", 12.99, R.drawable.viandefumee, "kg"));
        produits.add(new Epicerie(18, "Poisson fumé", 15.99, R.drawable.poissonfumee, "kg"));
        produits.add(new Epicerie(19, "Bar / Loup de mer", 14.99, R.drawable.poisson, "kg"));
        produits.add(new Epicerie(20, "Crabes", 13.99, R.drawable.crabe, "kg"));
        return produits;
    }
}