package com.exotimo.app;

import com.exotimo.app.modeles.ArticleCommande;
import com.exotimo.app.modeles.Produit;
import com.exotimo.app.modeles.Repas;
import com.exotimo.app.utilitaires.Constantes;
import com.exotimo.app.utilitaires.GestionnairePanier;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GestionnairePanierTest {

    @Before
    public void setUp() {
        GestionnairePanier.viderPanier();
    }

    @Test
    public void testAjouterProduitEtAgregation() {
        Produit p1 = new Produit(1, "Bananes plantains", 4.99, 0, Produit.CATEGORIE_EPICERIE);

        GestionnairePanier.ajouterProduit(p1, 2, null);
        assertEquals(1, GestionnairePanier.getArticles().size());
        assertEquals(2, GestionnairePanier.getArticles().get(0).getQuantite());

        // Ré-ajouter le même produit : la quantité doit être augmentée (2 + 3 = 5), pas de doublon
        GestionnairePanier.ajouterProduit(p1, 3, null);
        assertEquals(1, GestionnairePanier.getArticles().size());
        assertEquals(5, GestionnairePanier.getArticles().get(0).getQuantite());
    }

    @Test
    public void testAjouterRepasTaillesDifferentes() {
        Repas r1 = new Repas(2, "Thiéboudienne", 15.00, 0, 25);

        GestionnairePanier.ajouterProduit(r1, 1, "Moyen");
        GestionnairePanier.ajouterProduit(r1, 1, "Grand");

        // Deux tailles distinctes doivent créer deux entrées séparées
        List<ArticleCommande> articles = GestionnairePanier.getArticles();
        assertEquals(2, articles.size());
    }

    @Test
    public void testCalculTotalEtViderPanier() {
        Produit p1 = new Produit(1, "Attiéké", 5.00, 0, Produit.CATEGORIE_EPICERIE);
        GestionnairePanier.ajouterProduit(p1, 2, null); // 2 * 5.00 = 10.00 $

        assertEquals(10.00, GestionnairePanier.getTotal(), 0.001);

        GestionnairePanier.viderPanier();
        assertTrue(GestionnairePanier.getArticles().isEmpty());
        assertEquals(0.0, GestionnairePanier.getTotal(), 0.001);
    }

    @Test
    public void testQuantiteInvalideIgnoree() {
        Produit p1 = new Produit(1, "Mangue", 2.50, 0, Produit.CATEGORIE_EPICERIE);
        GestionnairePanier.ajouterProduit(p1, 0, null);
        GestionnairePanier.ajouterProduit(p1, -3, null);

        assertTrue(GestionnairePanier.getArticles().isEmpty());
    }

    @Test
    public void testProgrammePointsAccumulationEtUtilisation() {
        // Accumulation : 10 $ dépensés = 100 points (10 points par dollar)
        assertEquals(10, Constantes.POINTS_PAR_DOLLAR_DEPENSE);
        assertEquals(100, (int) Math.round(10.0 * Constantes.POINTS_PAR_DOLLAR_DEPENSE));

        // Utilisation : 100 points = 0,75 $ de rabais (0,0075 $ par point)
        assertEquals(0.0075, Constantes.VALEUR_DOLLAR_PAR_POINT, 0.00001);
        assertEquals(0.75, 100 * Constantes.VALEUR_DOLLAR_PAR_POINT, 0.0001);
    }
}
