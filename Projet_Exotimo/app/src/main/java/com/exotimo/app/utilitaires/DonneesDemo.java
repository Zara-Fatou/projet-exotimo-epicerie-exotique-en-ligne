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
        plats.add(new Repas(1, "Ndole", 18.99, R.drawable.ndole, 30,
                "Feuilles de ndolé mijotées à la pâte d'arachide, bœuf et crevettes, servies avec plantains ou riz."));
        plats.add(new Repas(2, "Poulet DG", 19.99, R.drawable.pouletdg, 35,
                "Poulet sauté aux bananes plantains dorées, carottes, poivrons et épices camerounaises."));
        plats.add(new Repas(3, "Tigadeguena", 17.99, R.drawable.tiguadeg, 40,
                "Ragoût traditionnel à la sauce d'arachide onctueuse et viande tendre, servi avec du riz blanc."));
        plats.add(new Repas(4, "Poulet Yassa", 16.99, R.drawable.pouletyassa, 25,
                "Poulet mariné au citron et à la moutarde, mijoté dans une sauce aux oignons caramélisés, servi avec du riz."));
        plats.add(new Repas(5, "Sushi", 18.49, R.drawable.sushi, 30,
                "Assortiment frais de makis et nigiris au saumon, avocat et concombre, accompagné de sauce soja et gingembre."));
        plats.add(new Repas(6, "Poulet à la moambe", 19.49, R.drawable.moambe, 35,
                "Poulet mijoté dans une sauce riche aux noix de palme et épices douces, servi avec riz ou manioc."));
        plats.add(new Repas(7, "Jollof Rice au poulet", 15.99, R.drawable.pouletyassa, 25,
                "Riz parfumé cuit dans une sauce tomate épicée aux poivrons et oignons, accompagné de poulet grillé."));
        plats.add(new Repas(8, "Pad thai aux crevettes", 21.99, R.drawable.padthai, 20,
                "Nouilles de riz sautées aux crevettes, œuf, germes de soja, arachides concassées et sauce tamarin."));
        plats.add(new Repas(9, "Poulet braisé", 16.49, R.drawable.pouletdg, 20,
                "Poulet mariné aux herbes et épices puis grillé au charbon, servi avec plantains frits et sauce piquante."));
        plats.add(new Repas(10, "Poisson braisé", 17.49, R.drawable.poissonbraise, 30,
                "Poisson entier mariné aux aromates et grillé, servi avec attiéké ou plantains et sauce tomate."));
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